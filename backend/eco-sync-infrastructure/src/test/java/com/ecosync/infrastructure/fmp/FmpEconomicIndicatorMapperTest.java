package com.ecosync.infrastructure.fmp;

import com.ecosync.domain.event.EconomicIndicator;
import com.ecosync.domain.event.IndicatorCategory;
import com.ecosync.domain.event.Importance;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class FmpEconomicIndicatorMapperTest {

    private final FmpEconomicIndicatorMapper sut = new FmpEconomicIndicatorMapper();

    private static final String COUNTRY_CODE = "US";

    private FmpEconomicIndicatorResponse response(String date, String event, String impact,
                                                   Double actual, Double estimate, Double previous, String unit) {
        return new FmpEconomicIndicatorResponse(date, COUNTRY_CODE, event, "USD",
                previous, estimate, actual, null, impact, null, unit);
    }

    @Nested
    @DisplayName("toDomain() — 카테고리 매핑")
    class CategoryMapping {

        @Test
        @DisplayName("Fed Interest Rate Decision 이벤트는 MONETARY_POLICY로 매핑된다")
        void toDomain_interestRateDecision_returnsMONETARY_POLICY() {
            FmpEconomicIndicatorResponse r = response("2026-06-11 18:00:00",
                    "Fed Interest Rate Decision", "High", null, 4.5, 4.5, "%");

            Optional<EconomicIndicator> result = sut.toDomain(r, COUNTRY_CODE);

            assertThat(result).isPresent();
            assertThat(result.get().getIndicatorCategory()).isEqualTo(IndicatorCategory.MONETARY_POLICY);
        }

        @Test
        @DisplayName("CPI MoM 이벤트는 INFLATION으로 매핑된다")
        void toDomain_cpiEvent_returnsINFLATION() {
            FmpEconomicIndicatorResponse r = response("2026-06-11 12:30:00",
                    "CPI MoM", "High", null, 0.3, 0.4, "%");

            Optional<EconomicIndicator> result = sut.toDomain(r, COUNTRY_CODE);

            assertThat(result).isPresent();
            assertThat(result.get().getIndicatorCategory()).isEqualTo(IndicatorCategory.INFLATION);
        }

        @Test
        @DisplayName("Nonfarm Payrolls 이벤트는 EMPLOYMENT로 매핑된다")
        void toDomain_payrollsEvent_returnsEMPLOYMENT() {
            FmpEconomicIndicatorResponse r = response("2026-06-06 12:30:00",
                    "Nonfarm Payrolls", "High", null, 185.0, 177.0, "K");

            Optional<EconomicIndicator> result = sut.toDomain(r, COUNTRY_CODE);

            assertThat(result).isPresent();
            assertThat(result.get().getIndicatorCategory()).isEqualTo(IndicatorCategory.EMPLOYMENT);
        }

        @Test
        @DisplayName("GDP Growth Rate 이벤트는 GROWTH로 매핑된다")
        void toDomain_gdpEvent_returnsGROWTH() {
            FmpEconomicIndicatorResponse r = response("2026-06-26 12:30:00",
                    "GDP Growth Rate QoQ", "High", null, 2.4, 2.3, "%");

            Optional<EconomicIndicator> result = sut.toDomain(r, COUNTRY_CODE);

            assertThat(result).isPresent();
            assertThat(result.get().getIndicatorCategory()).isEqualTo(IndicatorCategory.GROWTH);
        }

        @Test
        @DisplayName("Manufacturing PMI 이벤트는 LEADING으로 매핑된다")
        void toDomain_pmiEvent_returnsLEADING() {
            FmpEconomicIndicatorResponse r = response("2026-06-02 13:45:00",
                    "Manufacturing PMI", "Medium", null, 49.5, 48.7, null);

            Optional<EconomicIndicator> result = sut.toDomain(r, COUNTRY_CODE);

            assertThat(result).isPresent();
            assertThat(result.get().getIndicatorCategory()).isEqualTo(IndicatorCategory.LEADING);
        }

        @Test
        @DisplayName("Building Permits 이벤트는 HOUSING으로 매핑된다")
        void toDomain_buildingPermitsEvent_returnsHOUSING() {
            FmpEconomicIndicatorResponse r = response("2026-06-19 12:30:00",
                    "Building Permits", "Medium", null, 1.45, 1.38, "M");

            Optional<EconomicIndicator> result = sut.toDomain(r, COUNTRY_CODE);

            assertThat(result).isPresent();
            assertThat(result.get().getIndicatorCategory()).isEqualTo(IndicatorCategory.HOUSING);
        }

        @Test
        @DisplayName("매핑 키워드가 없는 이벤트는 UNKNOWN 카테고리로 저장된다")
        void toDomain_unmappedEvent_returnsUNKNOWN() {
            FmpEconomicIndicatorResponse r = response("2026-06-01 00:00:00",
                    "Foreign Bond Investment", "Low", null, null, -945.4, null);

            Optional<EconomicIndicator> result = sut.toDomain(r, COUNTRY_CODE);

            assertThat(result).isPresent();
            assertThat(result.get().getIndicatorCategory()).isEqualTo(IndicatorCategory.UNKNOWN);
        }
    }

    @Nested
    @DisplayName("toDomain() — impact 매핑")
    class ImpactMapping {

        @Test
        @DisplayName("High이면 Importance.HIGH로 매핑된다")
        void toDomain_highImpact_returnsHIGH() {
            FmpEconomicIndicatorResponse r = response("2026-06-11 18:00:00",
                    "Fed Interest Rate Decision", "High", null, 4.5, 4.5, "%");

            assertThat(sut.toDomain(r, COUNTRY_CODE))
                    .isPresent()
                    .get()
                    .extracting(EconomicIndicator::getImpact)
                    .isEqualTo(Importance.HIGH);
        }

        @Test
        @DisplayName("Medium이면 Importance.MEDIUM으로 매핑된다")
        void toDomain_mediumImpact_returnsMEDIUM() {
            FmpEconomicIndicatorResponse r = response("2026-06-02 13:45:00",
                    "Manufacturing PMI", "Medium", null, 49.5, 48.7, null);

            assertThat(sut.toDomain(r, COUNTRY_CODE))
                    .isPresent()
                    .get()
                    .extracting(EconomicIndicator::getImpact)
                    .isEqualTo(Importance.MEDIUM);
        }

        @Test
        @DisplayName("Low이면 Importance.LOW로 매핑된다")
        void toDomain_lowImpact_returnsLOW() {
            FmpEconomicIndicatorResponse r = response("2026-06-11 12:30:00",
                    "CPI MoM", "Low", null, 0.3, 0.4, "%");

            assertThat(sut.toDomain(r, COUNTRY_CODE))
                    .isPresent()
                    .get()
                    .extracting(EconomicIndicator::getImpact)
                    .isEqualTo(Importance.LOW);
        }

        @Test
        @DisplayName("impact가 null이면 Importance.LOW로 매핑된다")
        void toDomain_nullImpact_returnsLOW() {
            FmpEconomicIndicatorResponse r = response("2026-06-11 12:30:00",
                    "CPI MoM", null, null, 0.3, 0.4, "%");

            assertThat(sut.toDomain(r, COUNTRY_CODE))
                    .isPresent()
                    .get()
                    .extracting(EconomicIndicator::getImpact)
                    .isEqualTo(Importance.LOW);
        }
    }

    @Nested
    @DisplayName("toDomain() — 날짜/시각 파싱")
    class DateTimeParsing {

        @Test
        @DisplayName("시각이 00:00:00이면 eventTime은 null이다")
        void toDomain_midnightTime_setsEventTimeToNull() {
            FmpEconomicIndicatorResponse r = response("2026-06-11 00:00:00",
                    "CPI MoM", "High", null, 0.3, 0.4, "%");

            Optional<EconomicIndicator> result = sut.toDomain(r, COUNTRY_CODE);

            assertThat(result).isPresent();
            assertThat(result.get().getEventDate()).isEqualTo(LocalDate.of(2026, 6, 11));
            assertThat(result.get().getEventTime()).isNull();
        }

        @Test
        @DisplayName("시각이 있으면 eventDate와 eventTime이 각각 파싱된다")
        void toDomain_specificTime_parsesDateAndTime() {
            FmpEconomicIndicatorResponse r = response("2026-06-11 18:00:00",
                    "Fed Interest Rate Decision", "High", null, 4.5, 4.5, "%");

            Optional<EconomicIndicator> result = sut.toDomain(r, COUNTRY_CODE);

            assertThat(result).isPresent();
            assertThat(result.get().getEventDate()).isEqualTo(LocalDate.of(2026, 6, 11));
            assertThat(result.get().getEventTime()).isEqualTo(LocalTime.of(18, 0, 0));
        }

        @Test
        @DisplayName("날짜 형식이 잘못됐으면 Optional.empty()를 반환한다")
        void toDomain_invalidDateFormat_returnsEmpty() {
            FmpEconomicIndicatorResponse r = response("2026/06/11",
                    "CPI MoM", "High", null, 0.3, 0.4, "%");

            assertThat(sut.toDomain(r, COUNTRY_CODE)).isEmpty();
        }
    }

    @Nested
    @DisplayName("toDomain() — 필수 필드 누락")
    class MissingRequiredFields {

        @Test
        @DisplayName("event가 null이면 Optional.empty()를 반환한다")
        void toDomain_nullEvent_returnsEmpty() {
            FmpEconomicIndicatorResponse r = response("2026-06-11 18:00:00",
                    null, "High", null, 4.5, 4.5, "%");

            assertThat(sut.toDomain(r, COUNTRY_CODE)).isEmpty();
        }

        @Test
        @DisplayName("date가 null이면 Optional.empty()를 반환한다")
        void toDomain_nullDate_returnsEmpty() {
            FmpEconomicIndicatorResponse r = response(null,
                    "CPI MoM", "High", null, 0.3, 0.4, "%");

            assertThat(sut.toDomain(r, COUNTRY_CODE)).isEmpty();
        }
    }

    @Nested
    @DisplayName("toDomain() — 수치 필드 변환")
    class NumericFieldConversion {

        @Test
        @DisplayName("actual, estimate, previous가 null이면 null로 저장된다")
        void toDomain_nullNumericFields_storesNull() {
            FmpEconomicIndicatorResponse r = response("2026-06-11 18:00:00",
                    "Fed Interest Rate Decision", "High", null, null, null, "%");

            Optional<EconomicIndicator> result = sut.toDomain(r, COUNTRY_CODE);

            assertThat(result).isPresent();
            assertThat(result.get().getActual()).isNull();
            assertThat(result.get().getForecast()).isNull();
            assertThat(result.get().getPrevious()).isNull();
        }

        @Test
        @DisplayName("actual 값이 있으면 문자열로 변환된다")
        void toDomain_actualPresent_convertsToString() {
            FmpEconomicIndicatorResponse r = response("2026-06-11 18:00:00",
                    "Fed Interest Rate Decision", "High", 4.25, 4.5, 4.5, "%");

            Optional<EconomicIndicator> result = sut.toDomain(r, COUNTRY_CODE);

            assertThat(result).isPresent();
            assertThat(result.get().getActual()).isEqualTo("4.25");
            assertThat(result.get().getForecast()).isEqualTo("4.5");
            assertThat(result.get().getPrevious()).isEqualTo("4.5");
        }
    }

    @Nested
    @DisplayName("toDomain() — UID 생성")
    class UidGeneration {

        @Test
        @DisplayName("UID는 국가코드_이벤트명_날짜 형식으로 생성된다")
        void toDomain_normalEvent_generatesExpectedUid() {
            FmpEconomicIndicatorResponse r = response("2026-06-11 18:00:00",
                    "Fed Interest Rate Decision", "High", null, 4.5, 4.5, "%");

            Optional<EconomicIndicator> result = sut.toDomain(r, COUNTRY_CODE);

            assertThat(result).isPresent();
            assertThat(result.get().getUid())
                    .isEqualTo("US_FED_INTEREST_RATE_DECISION_2026-06-11");
        }

        @Test
        @DisplayName("UID가 100자를 초과하면 100자로 잘린다")
        void toDomain_longEventName_truncatesUidTo100Chars() {
            String longEvent = "CPI " + "A".repeat(200);
            FmpEconomicIndicatorResponse r = response("2026-06-11 12:30:00",
                    longEvent, "High", null, 0.3, 0.4, "%");

            Optional<EconomicIndicator> result = sut.toDomain(r, COUNTRY_CODE);

            assertThat(result).isPresent();
            assertThat(result.get().getUid()).hasSize(100);
        }
    }
}
