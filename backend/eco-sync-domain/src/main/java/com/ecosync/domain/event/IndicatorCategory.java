package com.ecosync.domain.event;

import java.util.List;

public enum IndicatorCategory {
    MONETARY_POLICY("통화정책", List.of("FOMC 금리 결정", "BOJ", "BOK 금통위")),
    INFLATION("물가", List.of("CPI", "Core CPI", "PCE")),
    EMPLOYMENT("고용", List.of("NFP", "실업률", "신규실업수당")),
    GROWTH("성장", List.of("GDP", "소매판매", "산업생산")),
    LEADING("경기선행", List.of("PMI 제조업", "ISM", "소비자신뢰지수")),
    HOUSING("주택", List.of("건설허가", "주택착공", "기존주택판매")),
    UNKNOWN("기타", List.of());

    private final String displayName;
    private final List<String> sampleIndicators;

    IndicatorCategory(String displayName, List<String> sampleIndicators) {
        this.displayName = displayName;
        this.sampleIndicators = sampleIndicators;
    }

    public String getDisplayName() { return displayName; }
    public List<String> getSampleIndicators() { return sampleIndicators; }
}
