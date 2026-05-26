package com.ecosync.domain.subscription;

import com.ecosync.domain.common.BaseCreated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
@NoArgsConstructor
public class SubscriptionCountry extends BaseCreated {
    private Long id;
    private Long subscriptionId;
    private String countryCode;
}
