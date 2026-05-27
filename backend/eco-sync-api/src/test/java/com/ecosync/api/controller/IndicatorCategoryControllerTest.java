package com.ecosync.api.controller;

import com.ecosync.api.config.SecurityConfig;
import com.ecosync.api.support.JsonDataEncoder;
import com.ecosync.application.port.in.GetIndicatorCategoriesUseCase;
import com.ecosync.domain.event.IndicatorCategory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IndicatorCategoryController.class)
@Import({SecurityConfig.class, JsonDataEncoder.class})
class IndicatorCategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetIndicatorCategoriesUseCase getIndicatorCategoriesUseCase;

    @Nested
    @DisplayName("GET /api/indicator-categories — 경제지표 카테고리 목록 조회")
    class GetCategories {

        @Test
        @DisplayName("200과 카테고리 목록을 반환한다")
        void getCategories_success() throws Exception {
            given(getIndicatorCategoriesUseCase.getCategories())
                    .willReturn(List.of(IndicatorCategory.INFLATION, IndicatorCategory.EMPLOYMENT));

            mockMvc.perform(get("/api/indicator-categories"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].code").value("INFLATION"))
                    .andExpect(jsonPath("$[0].name").value("물가"))
                    .andExpect(jsonPath("$[0].sampleIndicators[0]").value("CPI"))
                    .andExpect(jsonPath("$[1].code").value("EMPLOYMENT"))
                    .andExpect(jsonPath("$[1].name").value("고용"));

            then(getIndicatorCategoriesUseCase).should().getCategories();
        }

        @Test
        @DisplayName("카테고리가 없으면 빈 목록을 반환한다")
        void getCategories_empty_returnsEmptyList() throws Exception {
            given(getIndicatorCategoriesUseCase.getCategories()).willReturn(List.of());

            mockMvc.perform(get("/api/indicator-categories"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));

            then(getIndicatorCategoriesUseCase).should().getCategories();
        }
    }
}
