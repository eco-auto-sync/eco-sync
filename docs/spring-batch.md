# Spring Batch 개념 정리 (6.x / Spring Boot 4.x 기준)

## 핵심 구조 한눈에 보기

```
Job
└── Step (1..N)
    ├── Chunk-oriented Step   ← 데이터를 읽고/변환하고/쓰는 반복 단위
    │   ├── ItemReader
    │   ├── ItemProcessor  (선택)
    │   └── ItemWriter
    └── Tasklet Step          ← 단순 작업 한 번 (파일 삭제, API 한 번 호출 등)
```

---

## Job

배치 작업의 최상위 단위. 하나 이상의 Step으로 구성.

```java
@Bean
public Job holidayCollectionJob(JobRepository jobRepository, Step step) {
    return new JobBuilder("holidayCollectionJob", jobRepository)
            .start(step)
            .build();
}
```

**JobInstance vs JobExecution**

| 개념 | 설명 |
|---|---|
| `JobInstance` | Job + JobParameters 조합의 논리적 실행 단위. 한 번 COMPLETED되면 같은 파라미터로 재실행 불가. |
| `JobExecution` | JobInstance의 실제 한 번 실행 기록. FAILED → 재실행 시 새 JobExecution 생성. |

→ 매주 실행되는 배치는 실행마다 다른 파라미터(날짜 등)를 넘겨야 중복 실행 오류가 안 남:
```java
JobParameters params = new JobParametersBuilder()
        .addLocalDateTime("runAt", LocalDateTime.now())
        .toJobParameters();
jobLauncher.run(job, params);
```

---

## Step

Job 내의 독립적인 처리 단계. 각 Step은 성공/실패가 독립적으로 기록됨.

### Chunk-oriented Step (청크 처리)

데이터를 `chunkSize`개씩 끊어서 읽고 → 변환하고 → 쓰는 방식.
하나의 청크가 끝날 때 트랜잭션 커밋.

```
[read → process] × chunkSize → [write] → commit
[read → process] × chunkSize → [write] → commit
...
```

```java
@Bean
public Step holidayCollectionStep(JobRepository jobRepository,
                                   PlatformTransactionManager txManager) {
    return new StepBuilder("holidayCollectionStep", jobRepository)
            .<String, List<EconomicEvent>>chunk(1, txManager)  // <입력타입, 출력타입>
            .reader(reader())
            .processor(processor())
            .writer(writer())
            .build();
}
```

> `chunk(1, txManager)` → 거래소 1개를 읽을 때마다 write + commit.
> 거래소 하나 실패해도 나머지에 영향 없음.

### Tasklet Step (단순 작업)

청크가 필요 없는 단순 작업. `execute()` 한 번 호출 후 `RepeatStatus.FINISHED` 반환.

```java
@Bean
public Step cleanupStep(JobRepository jobRepository,
                         PlatformTransactionManager txManager) {
    return new StepBuilder("cleanupStep", jobRepository)
            .tasklet((contribution, chunkContext) -> {
                // 작업 내용
                return RepeatStatus.FINISHED;
            }, txManager)
            .build();
}
```

---

## ItemReader

데이터를 한 건씩 읽어서 반환. `null`을 반환하면 읽기 종료.

### ListItemReader (가장 단순)

미리 만들어진 List를 순서대로 반환.

```java
@Bean
public ItemReader<String> exchangeReader() {
    List<String> exchanges = List.of("KRX", "NYSE", "JPX", "SHSE", "HKEX", "LSE", "XETRA");
    return new ListItemReader<>(exchanges);
}
```

### 커스텀 ItemReader

```java
public class MyItemReader implements ItemReader<String> {
    private final Iterator<String> iterator;

    @Override
    public String read() {
        return iterator.hasNext() ? iterator.next() : null;  // null = 종료
    }
}
```

---

## ItemProcessor

읽은 아이템을 변환. 입력 타입 → 출력 타입. `null` 반환 시 해당 아이템을 write 목록에서 제외(skip).

```java
public class HolidayItemProcessor
        implements ItemProcessor<String, List<EconomicEvent>> {

    @Override
    public List<EconomicEvent> process(String exchange) {
        return fmpHolidayPort.fetchHolidays(exchange, LocalDate.now(), LocalDate.now().plusYears(1));
    }
}
```

> 이 프로젝트에서는 exchange code(String) → List\<EconomicEvent\>로 변환.
> Processor 출력이 List인 경우 Writer는 `List<List<EconomicEvent>>`를 받게 됨 → Writer에서 flatten 처리.

---

## ItemWriter

Processor 출력을 `chunkSize`개 모아서 한 번에 처리. `Chunk<? extends T>`로 받음.

```java
public class HolidayItemWriter implements ItemWriter<List<EconomicEvent>> {

    @Override
    public void write(Chunk<? extends List<EconomicEvent>> chunk) {
        List<EconomicEvent> all = chunk.getItems().stream()
                .flatMap(List::stream)
                .toList();
        economicEventPort.upsertAll(all);
    }
}
```

---

## JobRepository & JobOperator

### JobRepository

Job/Step 실행 이력을 DB에 저장.

**Spring Boot 4.x에서는 자동 구성이 제거됨** → `@EnableBatchProcessing` + `@EnableJdbcJobRepository`를 반드시 명시해야 함:

```java
@Configuration
@EnableBatchProcessing
@EnableJdbcJobRepository          // dataSource 빈을 자동으로 찾아 사용
public class BatchConfig {
}
```

`@EnableJdbcJobRepository` 없이 `@EnableBatchProcessing`만 사용하면 `ResourcelessJobRepository`(in-memory)가 기본 적용되어 **DB에 아무것도 저장되지 않음**.

`initialize-schema` 옵션:

| 값 | 동작 |
|---|---|
| `always` | 시작 시마다 배치 메타 테이블 DDL 강제 실행 |
| `embedded` | H2 등 임베디드 DB일 때만 DDL 실행 (Spring Boot 기본값) |
| `never` | DDL 실행 안 함 — 테이블을 직접 관리할 때 사용 |

이 프로젝트는 `never` + `01_schema.sql` 직접 관리.

---

### Batch 메타 테이블 구조

Spring Batch가 실행 이력을 저장하는 9개 테이블. 테이블명 앞에 기본 prefix `BATCH_`가 붙음.

```
BATCH_JOB_INSTANCE
BATCH_JOB_EXECUTION          ─┐
BATCH_JOB_EXECUTION_PARAMS    ├─ JOB_INSTANCE_ID FK
BATCH_JOB_EXECUTION_CONTEXT  ─┘
BATCH_STEP_EXECUTION          ─┐
BATCH_STEP_EXECUTION_CONTEXT  ─┘─ JOB_EXECUTION_ID FK

BATCH_JOB_INSTANCE_SEQ       — JOB_INSTANCE_ID 채번
BATCH_JOB_EXECUTION_SEQ      — JOB_EXECUTION_ID 채번
BATCH_STEP_EXECUTION_SEQ     — STEP_EXECUTION_ID 채번
```

**BATCH_JOB_INSTANCE**

`Job 이름 + JobParameters` 조합의 논리적 실행 단위. 동일 파라미터로는 재실행 불가.

| 컬럼 | 설명 |
|---|---|
| JOB_INSTANCE_ID | PK |
| JOB_NAME | Job 이름 (`"holidayCollectionJob"`) |
| JOB_KEY | JobParameters를 해시한 값. JOB_NAME + JOB_KEY가 UNIQUE |

**BATCH_JOB_EXECUTION**

JobInstance의 실제 실행 1회 기록. FAILED → 재시도 시 새 row 생성.

| 컬럼 | 설명 |
|---|---|
| JOB_EXECUTION_ID | PK |
| JOB_INSTANCE_ID | FK |
| STATUS | `STARTED`, `COMPLETED`, `FAILED`, `STOPPED` |
| START_TIME / END_TIME | 실행 시작·종료 시각 |
| EXIT_CODE | `COMPLETED`, `FAILED` 등 |
| EXIT_MESSAGE | 실패 시 스택트레이스 일부 |

**BATCH_JOB_EXECUTION_PARAMS**

실행 시 넘긴 JobParameters 저장. 파라미터별 1 row.

| 컬럼 | 설명 |
|---|---|
| PARAMETER_NAME | 파라미터 키 (`"runAt"`) |
| PARAMETER_TYPE | 타입 (`"java.time.LocalDateTime"`) |
| PARAMETER_VALUE | 값 |
| IDENTIFYING | `Y` = JobInstance 식별에 사용, `N` = 비식별 |

**BATCH_STEP_EXECUTION**

Step별 실행 기록. chunk 처리 통계 포함.

| 컬럼 | 설명 |
|---|---|
| STEP_EXECUTION_ID | PK |
| JOB_EXECUTION_ID | FK |
| STEP_NAME | Step 이름 (`"holidayCollectionStep"`) |
| READ_COUNT | ItemReader가 읽은 총 건수 |
| WRITE_COUNT | ItemWriter가 쓴 총 건수 |
| COMMIT_COUNT | 커밋 횟수 |
| ROLLBACK_COUNT | 롤백 횟수 |
| STATUS / EXIT_CODE | 실행 결과 |

**BATCH_JOB_EXECUTION_CONTEXT / BATCH_STEP_EXECUTION_CONTEXT**

Job·Step 실행 중간 상태를 직렬화해서 저장. 재시작 시 중단 지점부터 이어서 실행하는 데 사용.

**SEQ 테이블 3개**

MySQL에는 `AUTO_INCREMENT`가 있지만 Spring Batch는 DB 독립적인 채번 방식을 사용. ID=0으로 초기화 후 UPDATE로 채번.

---

### JobOperator

Job을 실행하는 컴포넌트. `@EnableBatchProcessing`이 자동 등록. `JobLauncher`는 6.x에서 deprecated.

```java
@RequiredArgsConstructor
public class HolidayCollectionJobConfig {

    private final JobOperator jobOperator;
    private final Job holidayCollectionJob;

    public void run() throws Exception {
        JobParameters params = new JobParametersBuilder()
                .addLocalDateTime("runAt", LocalDateTime.now())
                .toJobParameters();
        jobOperator.start(holidayCollectionJob, params);
    }
}
```

---

## 스케줄링

`@EnableScheduling` (EcoSyncBatchApplication에 이미 있음) + `@Scheduled`.

```java
@Scheduled(cron = "0 0 2 * * SUN")  // 매주 일요일 02:00
public void scheduleHolidayCollection() throws Exception {
    run();
}
```

---

## Spring Batch 버전별 주요 변경점

| 항목 | 4.x | 5.x | 6.x (현재) |
|---|---|---|---|
| Job 생성 | `jobBuilderFactory.get("name")` | `new JobBuilder("name", repo)` | 동일 |
| Step 생성 | `stepBuilderFactory.get("name")` | `new StepBuilder("name", repo)` | 동일 |
| chunk 설정 | `chunk(n, txManager)` | `chunk(n, txManager)` | `chunk(n).transactionManager(txManager)` |
| `@EnableBatchProcessing` | 필요 | Spring Boot가 자동 구성 | **다시 필요** (Spring Boot 4에서 자동 구성 제거) |
| JDBC 저장소 활성화 | — | 자동 | `@EnableJdbcJobRepository` 명시 필요 |
| Job 실행 | `JobLauncher.run()` | `JobLauncher.run()` | `JobOperator.start()` (JobLauncher deprecated) |
| 패키지 | `org.springframework.batch.core.*` | 동일 | `org.springframework.batch.core.job.*` 등 재편 |
| `JobBuilderFactory` | 있음 | **삭제됨** | — |
| `StepBuilderFactory` | 있음 | **삭제됨** | — |
| Writer 파라미터 | `List<T>` | `Chunk<? extends T>` | 동일 |

---

## 이 프로젝트에서의 전체 흐름 요약

```
@Scheduled / POST /jobs/holiday
        ↓
JobOperator.start(holidayCollectionJob, params)
        ↓
HolidayCollectionJob
  └── HolidayCollectionStep (chunk=1)
        ↓ read: "KRX"
        ↓ process: FmpHolidayPort.fetchHolidays("KRX", today, today+1년) → List<EconomicEvent>
        ↓ write: EconomicEventPort.upsertAll(events) + commit
        ↓ read: "NYSE"
        ↓ process: ...
        ↓ write: ...
        ...
        ↓ read: null (종료)
```

**실패 시 동작**: 특정 거래소 처리 중 예외 발생 → 해당 Step이 FAILED 상태로 기록됨.
재실행 시 JobRepository에서 마지막 실패 시점부터 이어서 실행하거나,
`faultTolerant().skip(Exception.class)` 설정으로 해당 아이템을 건너뛸 수 있음.
