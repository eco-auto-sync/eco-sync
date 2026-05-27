package com.ecosync.application.port.in;

import com.ecosync.domain.event.IndicatorCategory;
import com.ecosync.domain.event.Importance;

import java.util.List;

public interface CreateSubscriptionUseCase {

    record IndicatorCategoryCommand(IndicatorCategory category, Importance impact) {}

    record Command(String email, List<String> countryCodes, List<IndicatorCategoryCommand> indicatorCategories) {}

    record Result(Long id, String calendarUrl) {}

    Result create(Command command);
}
