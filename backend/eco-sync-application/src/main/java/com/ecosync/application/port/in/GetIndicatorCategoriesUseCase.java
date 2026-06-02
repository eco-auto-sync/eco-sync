package com.ecosync.application.port.in;

import com.ecosync.domain.event.IndicatorCategory;

import java.util.List;

public interface GetIndicatorCategoriesUseCase {
    List<IndicatorCategory> getCategories();
}
