package com.ecosync.application.port.in;

import com.ecosync.domain.event.IndicatorCategory;
import com.ecosync.domain.event.Importance;

import java.util.List;

public interface GetSubscriptionUseCase {

    record Query(String email) {}

    record IndicatorCategoryResult(IndicatorCategory indicatorCategory, Importance impact) {}

    record Result(Long id, String email, List<String> countryCodes, List<IndicatorCategoryResult> indicatorCategories, String calendarUrl) {}

    Result getByEmail(Query query);
}
