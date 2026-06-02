package com.ecosync.application.port.out;

import com.ecosync.domain.subscription.Subscription;
import com.ecosync.domain.subscription.SubscriptionCountry;
import com.ecosync.domain.subscription.SubscriptionIndicatorCategory;

import java.util.List;
import java.util.Optional;

public interface SubscriptionPort {
    Optional<Subscription> findById(Long id);
    Optional<Subscription> findByEmail(String email);
    Optional<Subscription> findByCalendarToken(String calendarToken);
    Subscription save(Subscription subscription);
    void saveCountries(List<SubscriptionCountry> countries);
    void deleteCountriesBySubscriptionId(Long subscriptionId);
    List<SubscriptionCountry> findCountriesBySubscriptionId(Long subscriptionId);
    void saveIndicatorCategories(List<SubscriptionIndicatorCategory> categories);
    void deleteIndicatorCategoriesBySubscriptionId(Long subscriptionId);
    List<SubscriptionIndicatorCategory> findIndicatorCategoriesBySubscriptionId(Long subscriptionId);
}
