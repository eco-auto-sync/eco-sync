package com.ecosync.domain.subscription;

import com.ecosync.domain.common.BaseCreated;
import com.ecosync.domain.event.IndicatorCategory;
import com.ecosync.domain.event.Importance;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
@NoArgsConstructor
public class SubscriptionIndicatorCategory extends BaseCreated {
    private Long id;
    private Long subscriptionId;
    private IndicatorCategory indicatorCategory;
    private Importance impact;
}
