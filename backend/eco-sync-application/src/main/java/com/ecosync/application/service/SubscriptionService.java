package com.ecosync.application.service;

import com.ecosync.application.exception.EcoSyncException;
import com.ecosync.application.exception.ErrorCode;
import com.ecosync.application.port.in.CancelSubscriptionUseCase;
import com.ecosync.application.port.in.CreateSubscriptionUseCase;
import com.ecosync.application.port.in.GetCountriesUseCase;
import com.ecosync.application.port.in.GetSubscriptionUseCase;
import com.ecosync.application.port.in.IndicatorCategoryCommand;
import com.ecosync.application.port.in.UpdateSubscriptionUseCase;
import com.ecosync.application.port.out.SubscriptionPort;
import com.ecosync.domain.subscription.Country;
import com.ecosync.domain.subscription.Subscription;
import com.ecosync.domain.subscription.SubscriptionCountry;
import com.ecosync.domain.subscription.SubscriptionIndicatorCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class SubscriptionService implements CreateSubscriptionUseCase, GetSubscriptionUseCase, UpdateSubscriptionUseCase, CancelSubscriptionUseCase {

    private final SubscriptionPort subscriptionPort;
    private final GetCountriesUseCase getCountriesUseCase;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Override
    public CreateSubscriptionUseCase.Result create(CreateSubscriptionUseCase.Command command) {
        validateCountryCodes(command.countryCodes());

        Optional<Subscription> existing = subscriptionPort.findByEmail(command.email());

        Subscription subscription;
        if (existing.isPresent()) {
            Subscription found = existing.get();
            if (found.isActive()) {
                throw new EcoSyncException(ErrorCode.DUPLICATE_SUBSCRIPTION);
            }
            found.restore();
            subscription = subscriptionPort.save(found);
        } else {
            subscription = subscriptionPort.save(Subscription.create(command.email()));
        }

        replaceCountriesAndCategories(subscription.getId(), command.countryCodes(), command.indicatorCategories());

        return new CreateSubscriptionUseCase.Result(subscription.getId(), buildCalendarUrl(subscription));
    }

    @Override
    @Transactional(readOnly = true)
    public GetSubscriptionUseCase.Result getByEmail(GetSubscriptionUseCase.Query query) {
        Subscription subscription = subscriptionPort.findByEmail(query.email())
                .filter(Subscription::isActive)
                .orElseThrow(() -> new EcoSyncException(ErrorCode.SUBSCRIPTION_NOT_FOUND));

        List<String> countryCodes = subscriptionPort.findCountriesBySubscriptionId(subscription.getId())
                .stream()
                .map(SubscriptionCountry::getCountryCode)
                .toList();

        List<GetSubscriptionUseCase.IndicatorCategoryResult> indicatorCategories = subscriptionPort
                .findIndicatorCategoriesBySubscriptionId(subscription.getId())
                .stream()
                .map(c -> new GetSubscriptionUseCase.IndicatorCategoryResult(c.getIndicatorCategory(), c.getImpact()))
                .toList();

        return new GetSubscriptionUseCase.Result(
                subscription.getId(), subscription.getEmail(), countryCodes, indicatorCategories, buildCalendarUrl(subscription));
    }

    @Override
    public UpdateSubscriptionUseCase.Result update(UpdateSubscriptionUseCase.Command command) {
        validateCountryCodes(command.countryCodes());

        Subscription subscription = subscriptionPort.findById(command.id())
                .filter(Subscription::isActive)
                .orElseThrow(() -> new EcoSyncException(ErrorCode.SUBSCRIPTION_NOT_FOUND));

        replaceCountriesAndCategories(subscription.getId(), command.countryCodes(), command.indicatorCategories());

        return new UpdateSubscriptionUseCase.Result(subscription.getId(), buildCalendarUrl(subscription));
    }

    @Override
    public void cancel(Long id) {
        Subscription subscription = subscriptionPort.findById(id)
                .filter(Subscription::isActive)
                .orElseThrow(() -> new EcoSyncException(ErrorCode.SUBSCRIPTION_NOT_FOUND));

        subscription.softDelete();
        subscriptionPort.save(subscription);
    }

    private void replaceCountriesAndCategories(Long subscriptionId,
                                               List<String> countryCodes,
                                               List<IndicatorCategoryCommand> indicatorCategories) {
        subscriptionPort.deleteCountriesBySubscriptionId(subscriptionId);
        subscriptionPort.deleteIndicatorCategoriesBySubscriptionId(subscriptionId);

        List<SubscriptionCountry> countries = countryCodes.stream()
                .map(code -> (SubscriptionCountry) SubscriptionCountry.builder()
                        .subscriptionId(subscriptionId)
                        .countryCode(code)
                        .build())
                .toList();
        subscriptionPort.saveCountries(countries);

        if (indicatorCategories != null && !indicatorCategories.isEmpty()) {
            List<SubscriptionIndicatorCategory> categories = indicatorCategories.stream()
                    .map(c -> (SubscriptionIndicatorCategory) SubscriptionIndicatorCategory.builder()
                            .subscriptionId(subscriptionId)
                            .indicatorCategory(c.indicatorCategory())
                            .impact(c.impact())
                            .build())
                    .toList();
            subscriptionPort.saveIndicatorCategories(categories);
        }
    }

    private String buildCalendarUrl(Subscription subscription) {
        return baseUrl + "/api/calendar/" + subscription.getCalendarToken() + "/subscribe";
    }

    private void validateCountryCodes(List<String> countryCodes) {
        Set<String> validCodes = getCountriesUseCase.getCountries().stream()
                .map(Country::code)
                .collect(Collectors.toSet());

        List<String> invalid = countryCodes.stream()
                .filter(code -> !validCodes.contains(code))
                .toList();

        if (!invalid.isEmpty()) {
            throw new EcoSyncException(ErrorCode.UNSUPPORTED_COUNTRY);
        }
    }
}
