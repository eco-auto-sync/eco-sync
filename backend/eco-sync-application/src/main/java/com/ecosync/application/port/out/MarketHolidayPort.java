package com.ecosync.application.port.out;

import com.ecosync.domain.event.MarketHoliday;

import java.util.List;

public interface MarketHolidayPort {
    List<MarketHoliday> findByExchanges(List<String> exchanges);
    void upsertAll(List<MarketHoliday> holidays);
}
