package com.ecosync.api.swagger;

import com.ecosync.api.dto.response.IndicatorCategoryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@Tag(name = "Indicator Categories", description = "경제지표 카테고리 목록")
public interface IndicatorCategoryApi {

    @Operation(summary = "경제지표 카테고리 목록 조회")
    List<IndicatorCategoryResponse> getCategories();
}
