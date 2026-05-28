package com.ecosync.api.dto.response;

import com.ecosync.application.port.in.GetSubscriptionUseCase;
import com.ecosync.application.port.in.IndicatorCategoryCommand;
import com.ecosync.domain.event.IndicatorCategory;
import com.ecosync.domain.event.Importance;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record GetSubscriptionResponse(
        @Schema(description = "구독 ID", example = "1") Long id,
        @Schema(description = "구독자 이메일", example = "user@example.com") String email,
        @Schema(description = "구독 중인 국가 코드 목록", example = "[\"KR\", \"US\"]") List<String> countryCodes,
        @Schema(description = "구독 중인 경제지표 카테고리 목록") List<IndicatorCategoryItem> indicatorCategories,
        @Schema(description = "ICS 구독 URL", example = "https://ecosync.com/api/calendar/abc123-uuid/subscribe") String calendarUrl
) {

    public static GetSubscriptionResponse from(GetSubscriptionUseCase.Result result) {
        List<IndicatorCategoryItem> categories = result.indicatorCategories().stream()
                .map(c -> new IndicatorCategoryItem(c.category(), c.impact()))
                .toList();
        return new GetSubscriptionResponse(
                result.id(), result.email(), result.countryCodes(), categories, result.calendarUrl());
    }

    public record IndicatorCategoryItem(
            @Schema(description = "카테고리 코드", example = "INFLATION") IndicatorCategory code,
            @Schema(description = "중요도 필터", example = "HIGH") Importance impact
    ) {}
}
