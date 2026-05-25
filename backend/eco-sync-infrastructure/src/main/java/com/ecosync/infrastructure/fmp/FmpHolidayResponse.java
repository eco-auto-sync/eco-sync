package com.ecosync.infrastructure.fmp;

import java.time.LocalDate;

public record FmpHolidayResponse(
        String exchange,
        LocalDate date,
        String name,
        Boolean isClosed,
        String adjOpenTime,
        String adjCloseTime
) {}
