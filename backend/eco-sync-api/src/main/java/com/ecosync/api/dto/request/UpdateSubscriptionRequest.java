package com.ecosync.api.dto.request;

import com.ecosync.domain.event.IndicatorCategory;
import com.ecosync.domain.event.Importance;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record UpdateSubscriptionRequest(
        @Schema(description = "변경할 국가 코드 목록 (1개 이상)", example = "[\"KR\", \"JP\", \"US\"]")
        @NotEmpty(message = "국가 코드는 1개 이상이어야 합니다.")
        List<String> countryCodes,

        @Schema(description = "변경할 경제지표 카테고리 목록 (빈 배열 = 휴장일만 구독)")
        List<IndicatorCategoryItem> indicatorCategories
) {
    public UpdateSubscriptionRequest {
        if (indicatorCategories == null) indicatorCategories = List.of();
    }

    public record IndicatorCategoryItem(
            @Schema(description = "카테고리 코드", example = "INFLATION") IndicatorCategory code,
            @Schema(description = "중요도 필터", example = "HIGH") Importance impact
    ) {}
}
