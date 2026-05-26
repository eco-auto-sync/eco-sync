package com.ecosync.domain.event;

import com.ecosync.domain.common.BaseUpdated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@SuperBuilder
@NoArgsConstructor
public class EconomicIndicator extends BaseUpdated {
    private Long id;
    private String uid;
    private String title;
    private LocalDate eventDate;
    private LocalTime eventTime;
    private String countryCode;
    private IndicatorCategory indicatorCategory;
    private Importance impact;
    private String actual;
    private String forecast;
    private String previous;
    private String unit;
}
