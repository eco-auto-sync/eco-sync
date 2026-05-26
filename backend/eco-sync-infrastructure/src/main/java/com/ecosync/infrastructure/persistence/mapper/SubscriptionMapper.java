package com.ecosync.infrastructure.persistence.mapper;

import com.ecosync.domain.subscription.Subscription;
import com.ecosync.domain.subscription.SubscriptionCountry;
import com.ecosync.domain.subscription.SubscriptionIndicatorCategory;
import com.ecosync.infrastructure.persistence.entity.SubscriptionCountryEntity;
import com.ecosync.infrastructure.persistence.entity.SubscriptionEntity;
import com.ecosync.infrastructure.persistence.entity.SubscriptionIndicatorCategoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {

    Subscription toDomain(SubscriptionEntity entity);

    SubscriptionEntity toEntity(Subscription domain);

    @Mapping(source = "subscription.id", target = "subscriptionId")
    SubscriptionCountry countryToDomain(SubscriptionCountryEntity entity);

    @Mapping(source = "subscriptionId", target = "subscription.id")
    SubscriptionCountryEntity countryToEntity(SubscriptionCountry domain);

    @Mapping(source = "subscription.id", target = "subscriptionId")
    SubscriptionIndicatorCategory indicatorCategoryToDomain(SubscriptionIndicatorCategoryEntity entity);

    @Mapping(source = "subscriptionId", target = "subscription.id")
    SubscriptionIndicatorCategoryEntity indicatorCategoryToEntity(SubscriptionIndicatorCategory domain);
}
