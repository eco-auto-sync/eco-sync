package com.ecosync.application.port.out;

import com.ecosync.domain.event.EconomicEvent;

import java.time.LocalDate;
import java.util.List;

public interface FmpHolidayPort {
    List<EconomicEvent> fetchHolidays(String exchange, LocalDate from, LocalDate to, String apiKey);
}
