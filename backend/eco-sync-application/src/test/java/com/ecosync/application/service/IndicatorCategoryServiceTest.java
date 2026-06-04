package com.ecosync.application.service;

import com.ecosync.domain.event.IndicatorCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class IndicatorCategoryServiceTest {

    private IndicatorCategoryService sut;

    @BeforeEach
    void setUp() {
        sut = new IndicatorCategoryService();
    }

    @Nested
    @DisplayName("getCategories() — 경제지표 카테고리 목록 조회")
    class GetCategories {

        @Test
        @DisplayName("카테고리 7개를 반환한다")
        void getCategories_returnsAllCategories() {
            List<IndicatorCategory> result = sut.getCategories();

            assertThat(result).hasSize(7);
        }

        @Test
        @DisplayName("모든 IndicatorCategory enum 값을 포함한다")
        void getCategories_containsAllEnumValues() {
            List<IndicatorCategory> result = sut.getCategories();

            assertThat(result).containsExactly(IndicatorCategory.values());
        }

        @Test
        @DisplayName("UNKNOWN을 제외한 카테고리는 표시명과 예시 지표를 갖는다")
        void getCategories_eachCategoryHasDisplayNameAndSamples() {
            List<IndicatorCategory> result = sut.getCategories();

            assertThat(result).filteredOn(c -> c != IndicatorCategory.UNKNOWN)
                    .allSatisfy(category -> {
                        assertThat(category.getDisplayName()).isNotBlank();
                        assertThat(category.getSampleIndicators()).isNotEmpty();
                    });
        }
    }
}
