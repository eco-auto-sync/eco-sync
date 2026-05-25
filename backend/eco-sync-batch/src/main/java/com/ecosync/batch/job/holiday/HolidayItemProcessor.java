package com.ecosync.batch.job.holiday;

import com.ecosync.application.port.out.FmpHolidayPort;
import com.ecosync.domain.event.EconomicEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.infrastructure.item.ItemProcessor;

import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
public class HolidayItemProcessor implements ItemProcessor<String, List<EconomicEvent>> {

    private final FmpHolidayPort fmpHolidayPort;
    private final String apiKey;

    @Override
    public List<EconomicEvent> process(String exchange) {
        LocalDate from = LocalDate.now();
        LocalDate to = from.plusYears(1);
        return fmpHolidayPort.fetchHolidays(exchange, from, to, apiKey);
    }
}
