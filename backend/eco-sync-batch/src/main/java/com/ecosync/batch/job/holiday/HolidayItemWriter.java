package com.ecosync.batch.job.holiday;

import com.ecosync.application.port.out.MarketHolidayPort;
import com.ecosync.domain.event.MarketHoliday;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

import java.util.List;

@RequiredArgsConstructor
public class HolidayItemWriter implements ItemWriter<List<MarketHoliday>> {

    private final MarketHolidayPort marketHolidayPort;

    @Override
    public void write(Chunk<? extends List<MarketHoliday>> chunk) {
        List<MarketHoliday> holidays = chunk.getItems().stream()
                .flatMap(List::stream)
                .toList();
        if (!holidays.isEmpty()) {
            marketHolidayPort.upsertAll(holidays);
        }
    }
}
