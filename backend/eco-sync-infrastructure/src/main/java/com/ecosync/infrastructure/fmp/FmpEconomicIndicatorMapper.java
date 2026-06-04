package com.ecosync.infrastructure.fmp;

import com.ecosync.domain.event.EconomicIndicator;
import com.ecosync.domain.event.IndicatorCategory;
import com.ecosync.domain.event.Importance;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
class FmpEconomicIndicatorMapper {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // TODO: FMP API는 카테고리 필드를 제공하지 않아 이벤트명 키워드로 분류 중.
    //  키워드 매칭은 FMP가 이벤트명을 어떻게 내려줄지 보장이 없어 근본적으로 불안정하다.
    //  장기적으로는 impact(High/Medium/Low)만으로 필터링하고 카테고리는 제거하거나,
    //  FMP 유료 플랜에서 카테고리 정보를 제공하는지 확인 후 대응 필요. (Option A)
    private static final List<Map.Entry<List<String>, IndicatorCategory>> CATEGORY_RULES = List.of(
            Map.entry(List.of("Interest Rate Decision", "Fed Funds", "FOMC", "Monetary Policy",
                    "BOJ", "ECB", "BOE", "BOK", "Base Rate"), IndicatorCategory.MONETARY_POLICY),
            Map.entry(List.of("CPI", "PCE", "PPI", "Inflation", "Price Index"),
                    IndicatorCategory.INFLATION),
            Map.entry(List.of("Payrolls", "Unemployment", "Jobless Claims", "JOLTs", "ADP",
                    "NFP", "Non-Farm"), IndicatorCategory.EMPLOYMENT),
            Map.entry(List.of("GDP", "Retail Sales", "Industrial Production", "Trade Balance"),
                    IndicatorCategory.GROWTH),
            Map.entry(List.of("PMI", "ISM", "Consumer Confidence", "Consumer Sentiment"),
                    IndicatorCategory.LEADING),
            Map.entry(List.of("Building Permits", "Housing Starts", "Home Sales"),
                    IndicatorCategory.HOUSING)
    );

    Optional<EconomicIndicator> toDomain(FmpEconomicIndicatorResponse response, String countryCode) {
        if (response.event() == null || response.date() == null) return Optional.empty();

        IndicatorCategory category = resolveCategory(response.event());

        LocalDateTime dateTime = parseDateTime(response.date());
        if (dateTime == null) return Optional.empty();

        LocalDate eventDate = dateTime.toLocalDate();
        LocalTime eventTime = dateTime.toLocalTime().equals(LocalTime.MIDNIGHT) ? null : dateTime.toLocalTime();
        String uid = buildUid(countryCode, response.event(), eventDate.toString());

        return Optional.of(EconomicIndicator.builder()
                .uid(uid)
                .title(response.event())
                .eventDate(eventDate)
                .eventTime(eventTime)
                .countryCode(countryCode)
                .indicatorCategory(category)
                .impact(parseImpact(response.impact()))
                .actual(formatValue(response.actual()))
                .forecast(formatValue(response.estimate()))
                .previous(formatValue(response.previous()))
                .unit(response.unit())
                .build());
    }

    private IndicatorCategory resolveCategory(String eventName) {
        String upperName = eventName.toUpperCase();
        for (Map.Entry<List<String>, IndicatorCategory> rule : CATEGORY_RULES) {
            for (String keyword : rule.getKey()) {
                if (upperName.contains(keyword.toUpperCase())) {
                    return rule.getValue();
                }
            }
        }
        return IndicatorCategory.UNKNOWN;
    }

    private LocalDateTime parseDateTime(String date) {
        try {
            return LocalDateTime.parse(date, DATE_TIME_FORMATTER);
        } catch (Exception e) {
            log.warn("[FMP] 날짜 파싱 실패: {}", date);
            return null;
        }
    }

    private Importance parseImpact(String impact) {
        if (impact == null) return Importance.LOW;
        return switch (impact) {
            case "High" -> Importance.HIGH;
            case "Medium" -> Importance.MEDIUM;
            default -> Importance.LOW;
        };
    }

    private String buildUid(String countryCode, String event, String date) {
        String sanitized = event.toUpperCase()
                .replaceAll("[^A-Z0-9]", "_")
                .replaceAll("_+", "_")
                .replaceAll("^_|_$", "");
        String uid = countryCode + "_" + sanitized + "_" + date;
        return uid.length() > 100 ? uid.substring(0, 100) : uid;
    }

    private String formatValue(Double value) {
        return value != null ? value.toString() : null;
    }
}
