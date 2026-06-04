package com.ecosync.batch.job.indicator;

import com.ecosync.application.port.out.EconomicIndicatorPort;
import com.ecosync.domain.event.EconomicIndicator;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

import java.util.List;

@RequiredArgsConstructor
public class IndicatorItemWriter implements ItemWriter<List<EconomicIndicator>> {

    private final EconomicIndicatorPort economicIndicatorPort;

    @Override
    public void write(Chunk<? extends List<EconomicIndicator>> chunk) {
        List<EconomicIndicator> indicators = chunk.getItems().stream()
                .flatMap(List::stream)
                .toList();
        if (!indicators.isEmpty()) {
            economicIndicatorPort.upsertAll(indicators);
        }
    }
}
