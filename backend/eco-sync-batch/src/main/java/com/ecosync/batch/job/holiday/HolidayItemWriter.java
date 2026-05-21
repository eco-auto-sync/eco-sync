package com.ecosync.batch.job.holiday;

import com.ecosync.application.port.out.EconomicEventPort;
import com.ecosync.domain.event.EconomicEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

import java.util.List;

@RequiredArgsConstructor
public class HolidayItemWriter implements ItemWriter<List<EconomicEvent>> {

    private final EconomicEventPort economicEventPort;

    @Override
    public void write(Chunk<? extends List<EconomicEvent>> chunk) {
        List<EconomicEvent> events = chunk.getItems().stream()
                .flatMap(List::stream)
                .toList();
        if (!events.isEmpty()) {
            economicEventPort.upsertAll(events);
        }
    }
}
