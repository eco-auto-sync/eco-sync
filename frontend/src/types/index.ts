export interface ApiResponse<T> {
  data: T;
  message?: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export interface Country {
  code: string;
  name: string;
  exchange: string;
  flag: string;
}

export type ImpactLevel = 'HIGH' | 'MEDIUM' | 'LOW';

export interface IndicatorCategory {
  code: string;
  name: string;
  sampleIndicators: string[];
}

export interface IndicatorCategorySelection {
  code: string;
  impact: ImpactLevel;
  countryCodes: string[]; // 구독 국가 전체 선택 시 전체 코드 배열
}

export interface Subscription {
  id: number;
  email: string;
  countryCodes: string[];
  indicatorCategories: IndicatorCategorySelection[];
  calendarUrl: string;
}
