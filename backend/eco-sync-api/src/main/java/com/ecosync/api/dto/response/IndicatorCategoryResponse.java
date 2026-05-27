package com.ecosync.api.dto.response;

import com.ecosync.domain.event.IndicatorCategory;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record IndicatorCategoryResponse(
        @Schema(description = "카테고리 코드", example = "INFLATION") String code,
        @Schema(description = "카테고리 표시명", example = "물가") String name,
        @Schema(description = "대표 지표 예시", example = "[\"CPI\", \"Core CPI\", \"PCE\"]") List<String> sampleIndicators
) {

    public static IndicatorCategoryResponse from(IndicatorCategory category) {
        return new IndicatorCategoryResponse(
                category.name(),
                category.getDisplayName(),
                category.getSampleIndicators()
        );
    }
}
