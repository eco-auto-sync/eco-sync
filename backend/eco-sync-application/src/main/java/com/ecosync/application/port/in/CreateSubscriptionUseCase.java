package com.ecosync.application.port.in;

import java.util.List;

public interface CreateSubscriptionUseCase {

    record Command(String email, List<String> countryCodes, List<IndicatorCategoryCommand> indicatorCategories) {}

    record Result(Long id, String calendarUrl) {}

    Result create(Command command);
}
