package com.ecosync.infrastructure.fmp;

public record FmpEconomicIndicatorResponse(
        String date,
        String country,
        String event,
        String currency,
        Double previous,
        Double estimate,
        Double actual,
        Double change,
        String impact,
        Double changePercentage,
        String unit
) {}
