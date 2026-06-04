package com.ecosync.batch.job.indicator;

import com.ecosync.application.port.out.FmpEconomicIndicatorPort;
import com.ecosync.domain.event.EconomicIndicator;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.infrastructure.item.ItemProcessor;

import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
public class IndicatorItemProcessor implements ItemProcessor<String, List<EconomicIndicator>> {

    private final FmpEconomicIndicatorPort fmpEconomicIndicatorPort;
    private final String apiKey;

    @Override
    public List<EconomicIndicator> process(String countryCode) {
        LocalDate today = LocalDate.now();
        LocalDate threeMonthsLater = today.plusMonths(3);

        return fmpEconomicIndicatorPort.fetchIndicators(countryCode, apiKey).stream()
                .filter(ei -> !ei.getEventDate().isBefore(today))
                .filter(ei -> !ei.getEventDate().isAfter(threeMonthsLater))
                .toList();
    }
}
