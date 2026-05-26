package com.ecosync.domain.subscription;

import com.ecosync.domain.common.BaseUpdated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
@NoArgsConstructor
public class SubscriptionCountry extends BaseUpdated {
    private Long id;
    private Long subscriptionId;
    private String countryCode;
}
