package com.ecosync.application.service;

import com.ecosync.application.port.in.GetIndicatorCategoriesUseCase;
import com.ecosync.domain.event.IndicatorCategory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IndicatorCategoryService implements GetIndicatorCategoriesUseCase {

    @Override
    public List<IndicatorCategory> getCategories() {
        return List.of(IndicatorCategory.values());
    }
}
