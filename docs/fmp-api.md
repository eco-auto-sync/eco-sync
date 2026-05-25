# Financial Modeling Prep (FMP) API

EcoSync에서 경제 일정 데이터 수집에 사용하는 외부 API.

- 공식 문서: https://site.financialmodelingprep.com/developer/docs
- 인증: 모든 요청에 API 키 필요
  - Query param: `?apikey=YOUR_KEY`
  - Header: `apikey: YOUR_KEY`

---

## 요금제

| 플랜 | 가격 | 호출 제한 | 커버리지 |
|---|---|---|---|
| Basic | 무료 | 250회/일 | 기본 |
| Starter | $19/월 | 300회/분 | US |
| Premium | $49/월 | 750회/분 | US, UK, Canada |
| Ultimate | $99/월 | 3,000회/분 | 글로벌 전체 |

> 배치로 주 1회 수집하면 Basic(무료)으로 충분. 서비스 규모 커지면 Starter 이상 검토.

---

## Phase 1 — 휴장일

### 거래소 목록 조회

국가/거래소 선택 화면에서 지원 거래소 목록을 가져올 때 사용.

```
GET https://financialmodelingprep.com/stable/all-exchange-market-hours
```

**응답 예시**
```json
[
  {
    "exchange": "KRX",
    "name": "Korea Exchange",
    "openingHour": "09:00 AM +09:00",
    "closingHour": "03:30 PM +09:00",
    "timezone": "Asia/Seoul",
    "isMarketOpen": false
  }
]
```

### 거래소별 휴장일 조회

구독한 거래소의 휴장일 데이터를 수집할 때 사용.

```
GET https://financialmodelingprep.com/stable/holidays-by-exchange
```

**파라미터**

| 파라미터 | 타입 | 필수 | 예시 | 설명 |
|---|---|---|---|---|
| `exchange` | string | ✅ | `KRX` | 거래소 코드 |
| `from` | date | | `2025-01-01` | 조회 시작일 |
| `to` | date | | `2025-12-31` | 조회 종료일 |

**응답 예시**
```json
[
  {
    "exchange": "KRX",
    "date": "2025-01-01",
    "name": "New Year's Day",
    "isClosed": true,
    "adjOpenTime": null,
    "adjCloseTime": null
  }
]
```

**주요 필드**
- `isClosed`: 완전 휴장 여부. `false`이면 단축 거래일 (adjOpenTime/adjCloseTime 참고)
- `adjOpenTime` / `adjCloseTime`: 단축 거래 시간 (휴장이 아닌 경우)

---

## 국가 → 거래소 매핑 (주요)

FMP API는 국가 단위가 아닌 거래소 단위로 동작. 사용자에게 국가로 보여주고 내부에서 매핑.

| 국가 | 거래소 코드 | 거래소명 |
|---|---|---|
| 한국 | KSC | Korea Stock Exchange |
| 미국 | NYSE | New York Stock Exchange |
| 미국 | NASDAQ | NASDAQ |
| 일본 | JPX | Japan Exchange Group |
| 중국 | SHH | Shanghai Stock Exchange |
| 홍콩 | HKSE | Hong Kong Exchanges |
| 유럽(독) | XETRA | Deutsche Boerse |
| 영국 | LSE | London Stock Exchange |

> 전체 거래소 목록은 `/stable/all-exchange-market-hours` 응답 참고.

---

## Phase 2 — 경제지표

### 경제지표 발표 일정 조회

```
GET https://financialmodelingprep.com/stable/economic-calendar
```

**파라미터**

| 파라미터 | 타입 | 필수 | 유료 | 예시 | 설명 |
|---|---|---|---|---|---|
| `country` | string | | | `US` | 국가 코드 (생략 시 전체) |
| `from` | date | | ✅ | `2026-01-01` | 조회 시작일 |
| `to` | date | | ✅ | `2026-04-01` | 조회 종료일 |

> `from` / `to`는 Starter 플랜 이상에서만 사용 가능. 최대 범위 90일.
> 무료 플랜에서는 `country`만 사용 가능 (반환 범위 미정).

**응답 예시**

```json
[
  {
    "date": "2026-04-08 23:50:00",
    "country": "JP",
    "event": "Foreign Bond Investment (Apr/04)",
    "currency": "JPY",
    "previous": -945.4,
    "estimate": null,
    "actual": -2462.4,
    "change": -1516.9,
    "impact": "Low",
    "changePercentage": -160.434,
    "unit": null
  }
]
```

**응답 필드 설명**

| 필드 | 타입 | 설명 |
|---|---|---|
| `date` | string | 발표 날짜+시각 (`YYYY-MM-DD HH:mm:ss`, UTC) |
| `country` | string | 국가 코드 (`US`, `JP`, `KR` 등) |
| `event` | string | 지표명 |
| `currency` | string | 통화 코드 (`USD`, `JPY` 등) |
| `previous` | number \| null | 직전 발표값 |
| `estimate` | number \| null | 예측값 (내부 컬럼명: `forecast`) |
| `actual` | number \| null | 실제 발표값 (발표 전 `null`) |
| `change` | number \| null | 이전값 대비 변화량 |
| `impact` | string | **중요도**: `"High"` / `"Medium"` / `"Low"` (파스칼 케이스) |
| `changePercentage` | number \| null | 변화율 (%) |
| `unit` | string \| null | 단위 (`%`, `B USD`, `K` 등) |

**중요도(impact) 내부 매핑**

| FMP 값 | 내부 Enum |
|---|---|
| `"High"` | `HIGH` |
| `"Medium"` | `MEDIUM` |
| `"Low"` | `LOW` |

---

## Phase 3 — 기업 실적 (예정)

추후 조사 필요. FMP의 Earnings Calendar API 활용 예정.
