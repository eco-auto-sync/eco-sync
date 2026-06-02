package com.ecosync.application.port.out;

import com.ecosync.domain.event.EconomicIndicator;
import com.ecosync.domain.event.MarketHoliday;

import java.util.List;

public interface IcsGeneratorPort {
    byte[] generate(List<MarketHoliday> holidays, List<EconomicIndicator> indicators);
}
