# Phase 2 기능 명세서 — 경제지표 발표일 캘린더 구독

## 서비스 개요

Phase 1의 ICS 구독 인프라(토큰 기반 URL) 위에 경제지표 발표일을 추가한다.
사용자는 국가 선택에 더해 관심 지표 카테고리를 선택하면, 하나의 ICS URL로
증시 휴장일 + 경제지표 발표일을 함께 구독할 수 있다.

---

## 개발 순서

1. **FE 개발** — API 연동 없이 mock 데이터로 화면 구현
2. **BE 테이블 재구조화** — `economic_events` 분리 + 신규 테이블 생성
3. **BE API 개발** — 카테고리 목록 조회 + 구독 CRUD 확장
4. **BE 배치 개발** — 경제지표 수집 + actual 갱신 배치

---

## 1단계: FE 개발 (mock 데이터)

### 화면 플로우 변경

```
랜딩 페이지
    ↓ 시작하기
국가 선택 페이지 (/subscribe)        ← 기존 유지
    ↓ 다음
카테고리 선택 페이지 (/subscribe/indicators)   ← 신규
    ↓ 구독 생성
URL 발급 페이지 (/subscribe/complete) ← 구독 요약 추가
```

> `/my` 에서 수정 시: 국가 선택 → 카테고리 선택 순서로 진행

---

### 카테고리 선택 페이지 (`/subscribe/indicators`)

**카테고리 카드 목록** (다중 선택, 0개 선택 = 휴장일만 구독)

| 코드 | 표시명 | 대표 지표 예시 (High Impact) |
|---|---|---|
| `MONETARY_POLICY` | 통화정책 | FOMC 금리 결정, BOJ, ECB, BOE, BOK |
| `INFLATION` | 물가 | CPI, Core CPI, PCE, Core PCE, PPI |
| `EMPLOYMENT` | 고용 | NFP, 실업률, 신규실업수당, JOLTs |
| `GROWTH` | 성장 | GDP, 소매판매, 산업생산, 무역수지 |
| `LEADING` | 경기선행 | PMI(제조/서비스), ISM, 소비자신뢰지수 |
| `HOUSING` | 주택 | 건설허가, 주택착공, 기존주택판매 |

**영향도 필터** (구독 단위로 저장)

| 값 | 의미 |
|---|---|
| `HIGH` | High Impact 지표만 |
| `MEDIUM` | High + Medium 포함 (기본값) |
| `LOW` | 전체 포함 |

**카드 구성**
- 카테고리명 + 아이콘
- 대표 지표 2~3개 태그
- 선택 시 emerald 강조 (Phase 1 국가 카드와 동일 패턴)

---

### URL 발급 페이지 (`/subscribe/complete`) — 변경

구독 내용 요약 섹션 추가:
- 선택 국가 N개
- 선택 카테고리 N개 (없으면 "휴장일만 구독")
- 영향도 필터

나머지는 Phase 1과 동일 (URL 복사, Google Calendar 추가 버튼).

---

### Mock 데이터 (`src/lib/mock-data.ts` 추가)

```ts
// 카테고리 목록
const MOCK_INDICATOR_CATEGORIES = [
  { code: "MONETARY_POLICY", name: "통화정책",
    sampleIndicators: ["FOMC 금리 결정", "BOJ", "BOK 금통위"] },
  { code: "INFLATION", name: "물가",
    sampleIndicators: ["CPI", "Core CPI", "PCE"] },
  { code: "EMPLOYMENT", name: "고용",
    sampleIndicators: ["NFP", "실업률", "신규실업수당"] },
  { code: "GROWTH", name: "성장",
    sampleIndicators: ["GDP", "소매판매", "산업생산"] },
  { code: "LEADING", name: "경기선행",
    sampleIndicators: ["PMI 제조업", "ISM", "소비자신뢰지수"] },
  { code: "HOUSING", name: "주택",
    sampleIndicators: ["건설허가", "주택착공", "기존주택판매"] },
]
```

---

## 2단계: BE 테이블 재구조화

### 기존 `economic_events` → `market_holidays` (rename + 컬럼 정리)

**제거 컬럼** (INDICATOR/EARNINGS 전용 — 휴장일에 불필요)
- `ticker`
- `importance`
- `category` (HOLIDAY 테이블이므로 컬럼 자체 제거)

**유지 컬럼**
- `uid`, `title`, `event_date`, `event_time`, `country_code`, `exchange`, `is_closed`
- `created_at`, `updated_at`

**도메인 클래스 변경**: `EconomicEvent` → `MarketHoliday`

---

### 신규 `economic_indicators` 테이블

| 컬럼 | 타입 | 설명 |
|---|---|---|
| id | BIGINT PK | |
| uid | VARCHAR(100) UNIQUE | iCal 중복 방지 (`{country}_{event}_{date}`) |
| title | VARCHAR(200) | 지표명 (예: US CPI MoM) |
| event_date | DATE | 발표 날짜 (UTC) |
| event_time | TIME | 발표 시각 (NULL = 시각 미정) |
| country_code | VARCHAR(10) | KR, US, JP … |
| indicator_category | VARCHAR(30) | MONETARY_POLICY / INFLATION / EMPLOYMENT / GROWTH / LEADING / HOUSING |
| impact | VARCHAR(10) | HIGH / MEDIUM / LOW |
| actual | VARCHAR(50) | 실제 발표값 (발표 전 NULL) |
| forecast | VARCHAR(50) | 예측값 |
| previous | VARCHAR(50) | 직전값 |
| unit | VARCHAR(20) | %, B USD, K … |
| created_at | DATETIME | |
| updated_at | DATETIME | |

> `actual` / `forecast` / `previous`는 값 형식이 지표마다 달라 VARCHAR 처리.

**신규 도메인 클래스**: `EconomicIndicator`

**신규 Enum**: `IndicatorCategory`
```
MONETARY_POLICY, INFLATION, EMPLOYMENT, GROWTH, LEADING, HOUSING
```

---

### 구독 관심사 테이블 — 전면 분리

기존 `subscription_interests` (generic key-value) + `InterestType` Enum 제거.
관심사 도메인별로 독립 테이블로 분리한다.

**`subscription_countries`** (기존 COUNTRY 관심사 → 분리)

| 컬럼 | 타입 | 설명 |
|---|---|---|
| subscription_id | BIGINT FK | |
| country_code | VARCHAR(10) | KR, US, JP … |

**`subscription_indicator_categories`** (신규 — Phase 2)

| 컬럼 | 타입 | 기본값 | 설명 |
|---|---|---|---|
| subscription_id | BIGINT FK | | |
| indicator_category | VARCHAR(30) | | MONETARY_POLICY / INFLATION / … |
| impact | VARCHAR(10) | MEDIUM | 카테고리별 중요도 필터 (HIGH / MEDIUM / LOW) |
| country_codes | VARCHAR(200) | NULL | 적용 국가 코드 (쉼표구분, NULL = 구독 국가 전체) |

> `impact: MEDIUM` = HIGH + MEDIUM 이상 포함.
> `country_codes: NULL` = 구독한 모든 국가에 적용.

---

## 3단계: BE API 개발

### 카테고리 목록 조회 (신규)

```
GET /api/indicator-categories
Response: [
  {
    "code": "INFLATION",
    "name": "물가",
    "sampleIndicators": ["CPI", "Core CPI", "PCE"]
  }
]
```

### 구독 생성 — Body 확장

```
POST /api/subscriptions
Body: {
  "email": "user@example.com",
  "countryCodes": ["KR", "US"],
  "indicatorCategories": [                         ← 신규 (빈 배열 허용)
    { "code": "INFLATION", "impact": "HIGH", "countryCodes": ["US"] },
    { "code": "EMPLOYMENT", "impact": "MEDIUM", "countryCodes": ["KR", "US"] }
  ]
}
Response: { "id": 1, "calendarUrl": "webcal://..." }
```

> `indicatorCategories[].countryCodes`: 해당 카테고리를 적용할 국가 코드 목록.
> 생략하거나 빈 배열이면 구독 국가 전체 적용 (서버 측에서 NULL 저장).

### 구독 수정 — Body 확장

```
PUT /api/subscriptions/{id}
Body: {
  "countryCodes": ["KR", "US", "JP"],
  "indicatorCategories": [
    { "code": "INFLATION", "impact": "HIGH", "countryCodes": ["US"] }
  ]
}
```

### 구독 재조회 — Response 확장

```
GET /api/subscriptions?email=user@example.com
Response: {
  "id": 1,
  "email": "...",
  "countryCodes": ["KR", "US"],
  "indicatorCategories": [
    { "code": "INFLATION", "impact": "HIGH", "countryCodes": ["US"] },
    { "code": "EMPLOYMENT", "impact": "MEDIUM", "countryCodes": ["KR", "US"] }
  ],
  "calendarUrl": "..."
}
```

### ICS 스트리밍 — 기존 엔드포인트 확장

```
GET /api/calendar/{token}/subscribe
Response: ICS 파일 (Content-Type: text/calendar)
```

동일한 URL. 구독에 `INDICATOR_CATEGORY`가 있으면 경제지표 이벤트를 합산 출력.
- 휴장일: 종일 이벤트 (DTSTART;VALUE=DATE)
- 경제지표: 시간 지정 이벤트 (DTSTART;TZID=UTC) + Description에 forecast / previous / actual 포함

---

## 4단계: BE 배치 개발

### 외부 API — FMP Economic Calendar

```
GET https://financialmodelingprep.com/stable/economic_calendar
Params: from={YYYY-MM-DD}, to={YYYY-MM-DD}, country={code}
```

**응답 예시**

```json
[
  {
    "date": "2026-05-07 18:00:00",
    "country": "US",
    "event": "Fed Interest Rate Decision",
    "actual": null,
    "previous": "4.50%",
    "estimate": "4.50%",
    "impact": "High",
    "unit": "%"
  }
]
```

**FMP country → 내부 country_code 매핑**

| FMP | 내부 |
|---|---|
| US | US |
| KR | KR |
| JP | JP |
| CN | CN |
| HK | HK |
| GB | GB |
| DE | DE |

**FMP event 이름 → indicator_category 매핑 (키워드 기준)**

| 키워드 포함 시 | indicator_category |
|---|---|
| Interest Rate Decision, Fed Funds, FOMC, Monetary Policy | MONETARY_POLICY |
| CPI, PCE, PPI, Inflation, Price Index | INFLATION |
| Payrolls, Unemployment, Jobless Claims, JOLTs, ADP | EMPLOYMENT |
| GDP, Retail Sales, Industrial Production, Trade Balance | GROWTH |
| PMI, ISM, Consumer Confidence, Consumer Sentiment | LEADING |
| Building Permits, Housing Starts, Home Sales | HOUSING |

> 매핑되지 않는 이벤트는 수집 제외 (또는 별도 UNKNOWN 카테고리 처리 검토).

---

### 배치 1: 경제지표 수집 배치 (신규)

- **주기**: 매일 새벽 3시 (휴장일 배치 이후)
- **수집 범위**: 오늘 기준 +3개월
- **처리**: 지원 국가 7개 순회 → FMP 응답 → category 매핑 → `uid` 기준 upsert
- **actual 처리**: `actual`이 null인 경우만 upsert (발표 후 값 보존)

### 배치 2: actual 갱신 배치 (신규)

- **주기**: 매일 오전 8시 (장 시작 전)
- **대상**: `event_date <= today AND actual IS NULL` 인 레코드
- **처리**: FMP 재호출 → actual 필드만 업데이트

---

## 제외 범위 (Phase 2)

- 기업 실적 (Earnings) — Phase 3
- 경제지표 Push / Email 알림
- 지표별 상세 페이지 (actual 히스토리, 차트)
- 카테고리별 국가 필터는 Phase 2에 포함 (단, 카테고리×국가 조합별 별도 impact 설정은 제외)
