-- EcoSync DB Schema
-- Phase 1: 국가별 증시 휴장일 ICS 구독
-- Phase 2: 경제지표 발표일 (예정)
-- Phase 3: 기업 실적 발표일 (예정)

-- ──────────────────────────────────────────────
-- 1. subscriptions
--    구독자. calendar_token(UUID)으로 ICS URL 생성.
--    재구독 시 deleted_at을 NULL로 복원해 재활성화.
-- ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS subscriptions
(
    id             BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '구독 PK',
    email          VARCHAR(255) NOT NULL                 COMMENT '구독자 이메일',
    calendar_token CHAR(36)     NOT NULL                 COMMENT 'ICS URL 식별자 (UUID)',
    created_by     VARCHAR(255) NULL                     COMMENT '생성자',
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성일시',
    updated_by     VARCHAR(255) NULL                     COMMENT '수정자',
    updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '수정일시',
    deleted_at     DATETIME     NULL                     COMMENT '삭제일시 (NULL = 활성)',
    PRIMARY KEY (id),
    UNIQUE KEY uq_subscriptions_email (email),
    UNIQUE KEY uq_subscriptions_token (calendar_token)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- ──────────────────────────────────────────────
-- 2. subscription_interests
--    구독 관심사. interest_type + interest_value 조합으로 Phase 1~3 커버.
--
--    Phase 1  COUNTRY    / KR, US, JP, CN, HK, GB, DE
--    Phase 2  IMPORTANCE / HIGH, MEDIUM, LOW
--    Phase 3  TICKER     / AAPL, TSLA, 005930 ...
--
--    subscription_interests ↔ economic_events 간 DB FK 없음.
--    ICS 생성 시 category + interest_value 기준으로 애플리케이션에서 필터링.
-- ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS subscription_interests
(
    id              BIGINT      NOT NULL AUTO_INCREMENT  COMMENT '구독 관심사 PK',
    subscription_id BIGINT      NOT NULL                 COMMENT '구독 FK',
    interest_type   VARCHAR(20) NOT NULL                 COMMENT '관심사 유형 (COUNTRY | IMPORTANCE | TICKER)',
    interest_value  VARCHAR(50) NOT NULL                 COMMENT '관심사 값 (KR, US | HIGH, MEDIUM | AAPL)',
    created_by      VARCHAR(255) NULL                    COMMENT '생성자',
    created_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성일시',
    updated_by      VARCHAR(255) NULL                    COMMENT '수정자',
    updated_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '수정일시',
    deleted_at      DATETIME    NULL                     COMMENT '삭제일시 (NULL = 활성)',
    PRIMARY KEY (id),
    KEY idx_si_subscription_id (subscription_id),
    CONSTRAINT fk_si_subscription FOREIGN KEY (subscription_id) REFERENCES subscriptions (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- ──────────────────────────────────────────────
-- 3. economic_events
--    경제 이벤트 마스터. uid(iCal UID)로 upsert 처리.
--
--    category별 사용 필드:
--      HOLIDAY    — country_code, exchange, is_closed, (event_time NULL)
--      INDICATOR  — country_code, importance, event_time
--      EARNINGS   — country_code, ticker, event_time
--
--    event_date는 UTC 기준.
--    배치가 uid 기준으로 upsert하므로 uid는 UNIQUE.
-- ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS economic_events
(
    id           BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '경제 이벤트 PK',
    uid          VARCHAR(255) NOT NULL                 COMMENT 'iCal UID — 배치 upsert 기준 키',
    title        VARCHAR(255) NOT NULL                 COMMENT '이벤트 제목',
    event_date   DATE         NOT NULL                 COMMENT '이벤트 날짜 (UTC)',
    event_time   TIME         NULL                     COMMENT '이벤트 시각 (NULL = 종일 이벤트)',
    country_code VARCHAR(10)  NOT NULL                 COMMENT '국가 코드 (KR, US 등)',
    exchange     VARCHAR(20)  NULL                     COMMENT '거래소 코드 (KRX, NYSE 등) — HOLIDAY 전용',
    ticker       VARCHAR(20)  NULL                     COMMENT '종목 코드 (AAPL, 005930 등) — EARNINGS 전용',
    category     VARCHAR(20)  NOT NULL                 COMMENT '이벤트 유형 (HOLIDAY | INDICATOR | EARNINGS)',
    importance   VARCHAR(10)  NULL                     COMMENT '중요도 (HIGH | MEDIUM | LOW) — INDICATOR 전용',
    is_closed    BOOLEAN      NULL                     COMMENT '완전 휴장 여부 — HOLIDAY 전용',
    created_by   VARCHAR(255) NULL                     COMMENT '생성자',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성일시',
    updated_by   VARCHAR(255) NULL                     COMMENT '수정자',
    updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '수정일시',
    PRIMARY KEY (id),
    UNIQUE KEY uq_ee_uid (uid),
    KEY idx_ee_category_country_date (category, country_code, event_date),
    KEY idx_ee_country_date (country_code, event_date)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- ──────────────────────────────────────────────
-- Spring Batch 6.x 메타테이블
-- ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS BATCH_JOB_INSTANCE
(
    JOB_INSTANCE_ID BIGINT       NOT NULL PRIMARY KEY,
    VERSION         BIGINT,
    JOB_NAME        VARCHAR(100) NOT NULL,
    JOB_KEY         VARCHAR(32)  NOT NULL,
    CONSTRAINT JOB_INST_UN UNIQUE (JOB_NAME, JOB_KEY)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS BATCH_JOB_EXECUTION
(
    JOB_EXECUTION_ID BIGINT       NOT NULL PRIMARY KEY,
    VERSION          BIGINT,
    JOB_INSTANCE_ID  BIGINT       NOT NULL,
    CREATE_TIME      DATETIME(6)  NOT NULL,
    START_TIME       DATETIME(6)  DEFAULT NULL,
    END_TIME         DATETIME(6)  DEFAULT NULL,
    STATUS           VARCHAR(10),
    EXIT_CODE        VARCHAR(2500),
    EXIT_MESSAGE     VARCHAR(2500),
    LAST_UPDATED     DATETIME(6),
    CONSTRAINT JOB_INST_EXEC_FK FOREIGN KEY (JOB_INSTANCE_ID) REFERENCES BATCH_JOB_INSTANCE (JOB_INSTANCE_ID)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS BATCH_JOB_EXECUTION_PARAMS
(
    JOB_EXECUTION_ID BIGINT       NOT NULL,
    PARAMETER_NAME   VARCHAR(100) NOT NULL,
    PARAMETER_TYPE   VARCHAR(100) NOT NULL,
    PARAMETER_VALUE  VARCHAR(2500),
    IDENTIFYING      CHAR(1)      NOT NULL,
    CONSTRAINT JOB_EXEC_PARAMS_FK FOREIGN KEY (JOB_EXECUTION_ID) REFERENCES BATCH_JOB_EXECUTION (JOB_EXECUTION_ID)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS BATCH_STEP_EXECUTION
(
    STEP_EXECUTION_ID  BIGINT       NOT NULL PRIMARY KEY,
    VERSION            BIGINT       NOT NULL,
    STEP_NAME          VARCHAR(100) NOT NULL,
    JOB_EXECUTION_ID   BIGINT       NOT NULL,
    CREATE_TIME        DATETIME(6)  NOT NULL,
    START_TIME         DATETIME(6)  DEFAULT NULL,
    END_TIME           DATETIME(6)  DEFAULT NULL,
    STATUS             VARCHAR(10),
    COMMIT_COUNT       BIGINT,
    READ_COUNT         BIGINT,
    FILTER_COUNT       BIGINT,
    WRITE_COUNT        BIGINT,
    READ_SKIP_COUNT    BIGINT,
    WRITE_SKIP_COUNT   BIGINT,
    PROCESS_SKIP_COUNT BIGINT,
    ROLLBACK_COUNT     BIGINT,
    EXIT_CODE          VARCHAR(2500),
    EXIT_MESSAGE       VARCHAR(2500),
    LAST_UPDATED       DATETIME(6),
    CONSTRAINT JOB_EXEC_STEP_FK FOREIGN KEY (JOB_EXECUTION_ID) REFERENCES BATCH_JOB_EXECUTION (JOB_EXECUTION_ID)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS BATCH_STEP_EXECUTION_CONTEXT
(
    STEP_EXECUTION_ID  BIGINT        NOT NULL PRIMARY KEY,
    SHORT_CONTEXT      VARCHAR(2500) NOT NULL,
    SERIALIZED_CONTEXT TEXT,
    CONSTRAINT STEP_EXEC_CTX_FK FOREIGN KEY (STEP_EXECUTION_ID) REFERENCES BATCH_STEP_EXECUTION (STEP_EXECUTION_ID)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS BATCH_JOB_EXECUTION_CONTEXT
(
    JOB_EXECUTION_ID   BIGINT        NOT NULL PRIMARY KEY,
    SHORT_CONTEXT      VARCHAR(2500) NOT NULL,
    SERIALIZED_CONTEXT TEXT,
    CONSTRAINT JOB_EXEC_CTX_FK FOREIGN KEY (JOB_EXECUTION_ID) REFERENCES BATCH_JOB_EXECUTION (JOB_EXECUTION_ID)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS BATCH_STEP_EXECUTION_SEQ
(
    ID         BIGINT NOT NULL,
    UNIQUE_KEY CHAR(1) NOT NULL,
    CONSTRAINT UNIQUE_KEY_UN UNIQUE (UNIQUE_KEY)
) ENGINE = InnoDB;

INSERT INTO BATCH_STEP_EXECUTION_SEQ (ID, UNIQUE_KEY)
SELECT *
FROM (SELECT 0 AS ID, '0' AS UNIQUE_KEY) AS tmp
WHERE NOT EXISTS (SELECT * FROM BATCH_STEP_EXECUTION_SEQ);

CREATE TABLE IF NOT EXISTS BATCH_JOB_EXECUTION_SEQ
(
    ID         BIGINT NOT NULL,
    UNIQUE_KEY CHAR(1) NOT NULL,
    CONSTRAINT UNIQUE_KEY_UN UNIQUE (UNIQUE_KEY)
) ENGINE = InnoDB;

INSERT INTO BATCH_JOB_EXECUTION_SEQ (ID, UNIQUE_KEY)
SELECT *
FROM (SELECT 0 AS ID, '0' AS UNIQUE_KEY) AS tmp
WHERE NOT EXISTS (SELECT * FROM BATCH_JOB_EXECUTION_SEQ);

CREATE TABLE IF NOT EXISTS BATCH_JOB_INSTANCE_SEQ
(
    ID         BIGINT NOT NULL,
    UNIQUE_KEY CHAR(1) NOT NULL,
    CONSTRAINT UNIQUE_KEY_UN UNIQUE (UNIQUE_KEY)
) ENGINE = InnoDB;

INSERT INTO BATCH_JOB_INSTANCE_SEQ (ID, UNIQUE_KEY)
SELECT *
FROM (SELECT 0 AS ID, '0' AS UNIQUE_KEY) AS tmp
WHERE NOT EXISTS (SELECT * FROM BATCH_JOB_INSTANCE_SEQ);
