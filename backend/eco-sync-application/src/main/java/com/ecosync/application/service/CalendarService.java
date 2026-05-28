package com.ecosync.application.service;

import com.ecosync.application.exception.EcoSyncException;
import com.ecosync.application.exception.ErrorCode;
import com.ecosync.application.port.in.GetCalendarUseCase;
import com.ecosync.application.port.in.GetCountriesUseCase;
import com.ecosync.application.port.out.EconomicIndicatorPort;
import com.ecosync.application.port.out.IcsGeneratorPort;
import com.ecosync.application.port.out.MarketHolidayPort;
import com.ecosync.application.port.out.SubscriptionPort;
import com.ecosync.domain.event.EconomicIndicator;
import com.ecosync.domain.event.MarketHoliday;
import com.ecosync.domain.subscription.Subscription;
import com.ecosync.domain.subscription.SubscriptionCountry;
import com.ecosync.domain.subscription.SubscriptionIndicatorCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CalendarService implements GetCalendarUseCase {

    private final SubscriptionPort subscriptionPort;
    private final MarketHolidayPort marketHolidayPort;
    private final EconomicIndicatorPort economicIndicatorPort;
    private final GetCountriesUseCase getCountriesUseCase;
    private final IcsGeneratorPort icsGeneratorPort;

    @Override
    public Result getCalendar(String token) {
        Subscription subscription = subscriptionPort.findByCalendarToken(token)
                .filter(Subscription::isActive)
                .orElseThrow(() -> new EcoSyncException(ErrorCode.CALENDAR_NOT_FOUND));

        Set<String> countryCodes = subscriptionPort.findCountriesBySubscriptionId(subscription.getId())
                .stream()
                .map(SubscriptionCountry::getCountryCode)
                .collect(Collectors.toSet());

        List<String> exchanges = getCountriesUseCase.getCountries().stream()
                .filter(c -> countryCodes.contains(c.code()))
                .flatMap(c -> Arrays.stream(c.exchange().split(",")).map(String::trim))
                .toList();

        List<MarketHoliday> holidays = marketHolidayPort.findByExchanges(exchanges);

        List<SubscriptionIndicatorCategory> indicatorCategories =
                subscriptionPort.findIndicatorCategoriesBySubscriptionId(subscription.getId());

        List<EconomicIndicator> indicators = indicatorCategories.stream()
                .flatMap(cat -> economicIndicatorPort
                        .findByCountryCodesAndCategoryAndImpacts(
                                countryCodes, cat.getIndicatorCategory(), cat.getImpact().allowedSet())
                        .stream())
                .toList();

        return new Result(icsGeneratorPort.generate(holidays, indicators));
    }
}
