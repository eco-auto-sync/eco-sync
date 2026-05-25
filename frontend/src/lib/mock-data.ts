export const MOCK_INDICATOR_CATEGORIES = [
  {
    code: 'MONETARY_POLICY',
    name: '통화정책',
    icon: '🏦',
    sampleIndicators: ['FOMC 금리 결정', 'BOJ', 'BOK 금통위'],
  },
  {
    code: 'INFLATION',
    name: '물가',
    icon: '📈',
    sampleIndicators: ['CPI', 'Core CPI', 'PCE'],
  },
  {
    code: 'EMPLOYMENT',
    name: '고용',
    icon: '👷',
    sampleIndicators: ['NFP', '실업률', '신규실업수당'],
  },
  {
    code: 'GROWTH',
    name: '성장',
    icon: '🌱',
    sampleIndicators: ['GDP', '소매판매', '산업생산'],
  },
  {
    code: 'LEADING',
    name: '경기선행',
    icon: '🔭',
    sampleIndicators: ['PMI 제조업', 'ISM', '소비자신뢰지수'],
  },
  {
    code: 'HOUSING',
    name: '주택',
    icon: '🏠',
    sampleIndicators: ['건설허가', '주택착공', '기존주택판매'],
  },
];

export const COUNTRIES = [
  { code: "KR", name: "한국", exchange: "KRX", flag: "🇰🇷" },
  { code: "US", name: "미국", exchange: "NYSE / NASDAQ", flag: "🇺🇸" },
  { code: "JP", name: "일본", exchange: "JPX", flag: "🇯🇵" },
  { code: "CN", name: "중국", exchange: "SHSE", flag: "🇨🇳" },
  { code: "HK", name: "홍콩", exchange: "HKEX", flag: "🇭🇰" },
  { code: "GB", name: "영국", exchange: "LSE", flag: "🇬🇧" },
  { code: "DE", name: "독일", exchange: "XETRA", flag: "🇩🇪" },
];

export const MOCK_SUBSCRIPTION = {
  id: 1,
  email: "user@example.com",
  countryCodes: ["KR", "US"],
  calendarToken: "abc123-def456-ghi789",
  calendarUrl: "webcal://localhost:8080/api/calendar/abc123-def456-ghi789/subscribe",
};
