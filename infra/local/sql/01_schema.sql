-- EcoSync DB Schema
-- Phase 1: 국가별 증시 휴장일 ICS 구독
-- Phase 2: 경제지표 발표일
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
-- 2. subscription_countries
--    구독 국가 목록. subscriptions와 1:N 관계.
-- ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS subscription_countries
(
    id              BIGINT      NOT NULL AUTO_INCREMENT  COMMENT '구독 국가 PK',
    subscription_id BIGINT      NOT NULL                 COMMENT '구독 FK',
    country_code    VARCHAR(10) NOT NULL                 COMMENT '국가 코드 (KR, US 등)',
    created_by      VARCHAR(255) NULL                    COMMENT '생성자',
    created_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성일시',
    updated_by      VARCHAR(255) NULL                    COMMENT '수정자',
    updated_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '수정일시',
    PRIMARY KEY (id),
    KEY idx_sc_subscription_id (subscription_id),
    CONSTRAINT fk_sc_subscription FOREIGN KEY (subscription_id) REFERENCES subscriptions (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- ──────────────────────────────────────────────
-- 3. subscription_indicator_categories
--    구독 경제지표 카테고리. subscriptions와 1:N 관계.
--    impact(중요도)는 해당 카테고리에서 수신할 최소 중요도 기준.
-- ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS subscription_indicator_categories
(
    id                 BIGINT      NOT NULL AUTO_INCREMENT  COMMENT '구독 경제지표 카테고리 PK',
    subscription_id    BIGINT      NOT NULL                 COMMENT '구독 FK',
    indicator_category VARCHAR(30) NOT NULL                 COMMENT '카테고리 (MONETARY_POLICY | INFLATION | EMPLOYMENT | GROWTH | LEADING | HOUSING)',
    impact             VARCHAR(10) NOT NULL                 COMMENT '중요도 필터 (HIGH | MEDIUM | LOW)',
    created_by         VARCHAR(255) NULL                    COMMENT '생성자',
    created_at         DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성일시',
    updated_by         VARCHAR(255) NULL                    COMMENT '수정자',
    updated_at         DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '수정일시',
    PRIMARY KEY (id),
    KEY idx_sic_subscription_id (subscription_id),
    CONSTRAINT fk_sic_subscription FOREIGN KEY (subscription_id) REFERENCES subscriptions (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- ──────────────────────────────────────────────
-- 4. market_holidays
--    거래소 휴장일 마스터. uid(iCal UID)로 upsert 처리.
--    배치가 FMP API에서 수집해 저장.
-- ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS market_holidays
(
    id           BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '휴장일 PK',
    uid          VARCHAR(255) NOT NULL                 COMMENT 'iCal UID — 배치 upsert 기준 키',
    title        VARCHAR(255) NOT NULL                 COMMENT '이벤트 제목',
    event_date   DATE         NOT NULL                 COMMENT '이벤트 날짜 (UTC)',
    event_time   TIME         NULL                     COMMENT '이벤트 시각 (NULL = 종일 이벤트)',
    country_code VARCHAR(10)  NOT NULL                 COMMENT '국가 코드 (KR, US 등)',
    exchange     VARCHAR(20)  NULL                     COMMENT '거래소 코드 (KRX, NYSE 등)',
    is_closed    BOOLEAN      NULL                     COMMENT '완전 휴장 여부',
    created_by   VARCHAR(255) NULL                     COMMENT '생성자',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성일시',
    updated_by   VARCHAR(255) NULL                     COMMENT '수정자',
    updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '수정일시',
    PRIMARY KEY (id),
    UNIQUE KEY uq_mh_uid (uid),
    KEY idx_mh_exchange_date (exchange, event_date),
    KEY idx_mh_country_date (country_code, event_date)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- ──────────────────────────────────────────────
-- 5. economic_indicators
--    경제지표 발표일 마스터. uid(iCal UID)로 upsert 처리.
--    배치가 FMP API에서 수집해 저장.
-- ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS economic_indicators
(
    id                 BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '경제지표 PK',
    uid                VARCHAR(255) NOT NULL                 COMMENT 'iCal UID — 배치 upsert 기준 키',
    title              VARCHAR(200) NOT NULL                 COMMENT '지표명',
    event_date         DATE         NOT NULL                 COMMENT '발표 날짜 (UTC)',
    event_time         TIME         NULL                     COMMENT '발표 시각 (NULL = 시각 미정)',
    country_code       VARCHAR(10)  NOT NULL                 COMMENT '국가 코드',
    indicator_category VARCHAR(30)  NOT NULL                 COMMENT '카테고리 (MONETARY_POLICY | INFLATION | EMPLOYMENT | GROWTH | LEADING | HOUSING)',
    impact             VARCHAR(10)  NOT NULL                 COMMENT '중요도 (HIGH | MEDIUM | LOW)',
    actual             VARCHAR(50)  NULL                     COMMENT '실제 발표값 (발표 전 NULL)',
    forecast           VARCHAR(50)  NULL                     COMMENT '예측값',
    previous           VARCHAR(50)  NULL                     COMMENT '직전값',
    unit               VARCHAR(20)  NULL                     COMMENT '단위 (%, B USD, K 등)',
    created_by         VARCHAR(255) NULL                     COMMENT '생성자',
    created_at         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성일시',
    updated_by         VARCHAR(255) NULL                     COMMENT '수정자',
    updated_at         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '수정일시',
    PRIMARY KEY (id),
    UNIQUE KEY uq_ei_uid (uid),
    KEY idx_ei_category_country_date (indicator_category, country_code, event_date),
    KEY idx_ei_country_date (country_code, event_date)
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
