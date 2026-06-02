package com.ecosync.api.controller;

import com.ecosync.api.dto.response.IndicatorCategoryResponse;
import com.ecosync.api.swagger.IndicatorCategoryApi;
import com.ecosync.application.port.in.GetIndicatorCategoriesUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/indicator-categories")
@RequiredArgsConstructor
public class IndicatorCategoryController implements IndicatorCategoryApi {

    private final GetIndicatorCategoriesUseCase getIndicatorCategoriesUseCase;

    @Override
    @GetMapping
    public List<IndicatorCategoryResponse> getCategories() {
        return getIndicatorCategoriesUseCase.getCategories().stream()
                .map(IndicatorCategoryResponse::from)
                .toList();
    }
}
