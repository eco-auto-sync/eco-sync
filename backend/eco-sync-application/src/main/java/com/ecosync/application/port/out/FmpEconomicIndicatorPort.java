package com.ecosync.application.port.out;

import com.ecosync.domain.event.EconomicIndicator;

import java.util.List;

public interface FmpEconomicIndicatorPort {
    List<EconomicIndicator> fetchIndicators(String countryCode, String apiKey);
}
