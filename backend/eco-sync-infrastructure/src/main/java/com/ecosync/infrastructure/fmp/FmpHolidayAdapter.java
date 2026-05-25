package com.ecosync.infrastructure.fmp;

import com.ecosync.application.port.out.FmpHolidayPort;
import com.ecosync.domain.event.EconomicEvent;
import com.ecosync.domain.event.EventCategory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(name = "fmp.enabled", havingValue = "true")
public class FmpHolidayAdapter implements FmpHolidayPort {

    private final RestClient fmpRestClient;

    private static final Map<String, String> EXCHANGE_TO_COUNTRY = Map.of(
            "KSC",   "KR",
            "NYSE",  "US",
            "JPX",   "JP",
            "SHH",   "CN",
            "HKSE",  "HK",
            "LSE",   "GB",
            "XETRA", "DE"
    );

    @Override
    public List<EconomicEvent> fetchHolidays(String exchange, LocalDate from, LocalDate to, String apiKey) {
        List<FmpHolidayResponse> responses;
        try {
            responses = fmpRestClient.get()
                    .uri(uri -> uri
                            .path("/stable/holidays-by-exchange")
                            .queryParam("exchange", exchange)
                            .queryParam("from", from)
                            .queryParam("to", to)
                            .queryParam("apikey", apiKey)
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
        } catch (HttpClientErrorException.BadRequest e) {
            log.warn("[FMP] {} 거래소 휴장일 조회 실패 (플랜 미지원 또는 잘못된 코드): {}", exchange, e.getResponseBodyAsString());
            return List.of();
        }

        if (responses == null) return List.of();

        String countryCode = EXCHANGE_TO_COUNTRY.getOrDefault(exchange, "UNKNOWN");
        return responses.stream()
                .map(r -> {
                    EconomicEvent event = EconomicEvent.builder()
                            .uid("HOLIDAY_" + r.exchange() + "_" + r.date())
                            .title(r.name())
                            .eventDate(r.date())
                            .countryCode(countryCode)
                            .exchange(r.exchange())
                            .category(EventCategory.HOLIDAY)
                            .isClosed(Boolean.TRUE.equals(r.isClosed()))
                            .build();
                    return event;
                })
                .toList();
    }
}
