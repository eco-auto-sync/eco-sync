package com.ecosync.infrastructure.fmp;

import com.ecosync.application.port.out.FmpEconomicIndicatorPort;
import com.ecosync.domain.event.EconomicIndicator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

@Slf4j
@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(name = "fmp.enabled", havingValue = "true")
public class FmpEconomicIndicatorAdapter implements FmpEconomicIndicatorPort {

    private final RestClient fmpRestClient;
    private final FmpEconomicIndicatorMapper mapper;

    @Override
    public List<EconomicIndicator> fetchIndicators(String countryCode, String apiKey) {
        List<FmpEconomicIndicatorResponse> responses;
        try {
            responses = fmpRestClient.get()
                    .uri(uri -> uri
                            .path("/stable/economic-calendar")
                            .queryParam("country", countryCode)
                            .queryParam("apikey", apiKey)
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
        } catch (HttpClientErrorException e) {
            log.warn("[FMP] {} 경제지표 조회 실패: {}", countryCode, e.getResponseBodyAsString());
            return List.of();
        }

        if (responses == null) return List.of();

        return responses.stream()
                .map(r -> mapper.toDomain(r, countryCode))
                .filter(opt -> opt.isPresent())
                .map(opt -> opt.get())
                .toList();
    }
}
