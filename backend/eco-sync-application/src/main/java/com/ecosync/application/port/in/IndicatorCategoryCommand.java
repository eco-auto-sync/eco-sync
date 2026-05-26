package com.ecosync.application.port.in;

import com.ecosync.domain.event.IndicatorCategory;
import com.ecosync.domain.event.Importance;

public record IndicatorCategoryCommand(IndicatorCategory indicatorCategory, Importance impact) {}
