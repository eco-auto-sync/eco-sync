package com.ecosync.application.port.out;

import com.ecosync.domain.event.MarketHoliday;

import java.time.LocalDate;
import java.util.List;

public interface FmpHolidayPort {
    List<MarketHoliday> fetchHolidays(String exchange, LocalDate from, LocalDate to, String apiKey);
}
