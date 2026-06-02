package com.ecosync.infrastructure.persistence.adapter;

import com.ecosync.application.port.out.SubscriptionPort;
import com.ecosync.domain.subscription.Subscription;
import com.ecosync.domain.subscription.SubscriptionCountry;
import com.ecosync.domain.subscription.SubscriptionIndicatorCategory;
import com.ecosync.infrastructure.persistence.entity.SubscriptionEntity;
import com.ecosync.infrastructure.persistence.mapper.SubscriptionMapper;
import com.ecosync.infrastructure.persistence.repository.SubscriptionCountryJpaRepository;
import com.ecosync.infrastructure.persistence.repository.SubscriptionIndicatorCategoryJpaRepository;
import com.ecosync.infrastructure.persistence.repository.SubscriptionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SubscriptionAdapter implements SubscriptionPort {

    private final SubscriptionJpaRepository subscriptionRepository;
    private final SubscriptionCountryJpaRepository countryRepository;
    private final SubscriptionIndicatorCategoryJpaRepository indicatorCategoryRepository;
    private final SubscriptionMapper mapper;

    @Override
    public Optional<Subscription> findById(Long id) {
        return subscriptionRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Subscription> findByEmail(String email) {
        return subscriptionRepository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public Optional<Subscription> findByCalendarToken(String calendarToken) {
        return subscriptionRepository.findByCalendarToken(calendarToken).map(mapper::toDomain);
    }

    @Override
    public Subscription save(Subscription subscription) {
        SubscriptionEntity entity;
        if (subscription.getId() == null) {
            entity = mapper.toEntity(subscription);
        } else {
            entity = subscriptionRepository.findById(subscription.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Subscription not found: " + subscription.getId()));
            if (subscription.isActive()) {
                entity.restore();
            } else {
                entity.softDelete();
            }
        }
        return mapper.toDomain(subscriptionRepository.save(entity));
    }

    @Override
    public void saveCountries(List<SubscriptionCountry> countries) {
        countries.forEach(country -> countryRepository.save(mapper.countryToEntity(country)));
    }

    @Override
    public void deleteCountriesBySubscriptionId(Long subscriptionId) {
        countryRepository.deleteBySubscriptionId(subscriptionId);
    }

    @Override
    public List<SubscriptionCountry> findCountriesBySubscriptionId(Long subscriptionId) {
        return countryRepository.findBySubscription_Id(subscriptionId)
                .stream()
                .map(mapper::countryToDomain)
                .toList();
    }

    @Override
    public void saveIndicatorCategories(List<SubscriptionIndicatorCategory> categories) {
        categories.forEach(category -> indicatorCategoryRepository.save(mapper.indicatorCategoryToEntity(category)));
    }

    @Override
    public void deleteIndicatorCategoriesBySubscriptionId(Long subscriptionId) {
        indicatorCategoryRepository.deleteBySubscriptionId(subscriptionId);
    }

    @Override
    public List<SubscriptionIndicatorCategory> findIndicatorCategoriesBySubscriptionId(Long subscriptionId) {
        return indicatorCategoryRepository.findBySubscription_Id(subscriptionId)
                .stream()
                .map(mapper::indicatorCategoryToDomain)
                .toList();
    }
}
