package com.ecosync.application.service;

import com.ecosync.application.exception.EcoSyncException;
import com.ecosync.application.exception.ErrorCode;
import com.ecosync.application.port.in.CreateSubscriptionUseCase;
import com.ecosync.application.port.in.CreateSubscriptionUseCase.Command;
import com.ecosync.application.port.in.CreateSubscriptionUseCase.Result;
import com.ecosync.application.port.in.GetCountriesUseCase;
import com.ecosync.application.port.in.GetSubscriptionUseCase;
import com.ecosync.application.port.in.IndicatorCategoryCommand;
import com.ecosync.application.port.in.UpdateSubscriptionUseCase;
import com.ecosync.application.port.out.SubscriptionPort;
import com.ecosync.domain.event.IndicatorCategory;
import com.ecosync.domain.event.Importance;
import com.ecosync.domain.subscription.Country;
import com.ecosync.domain.subscription.Subscription;
import com.ecosync.domain.subscription.SubscriptionCountry;
import com.ecosync.domain.subscription.SubscriptionIndicatorCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private SubscriptionPort subscriptionPort;

    @Mock
    private GetCountriesUseCase getCountriesUseCase;

    @InjectMocks
    private SubscriptionService sut;

    @Captor
    private ArgumentCaptor<List<SubscriptionCountry>> countriesCaptor;

    @Captor
    private ArgumentCaptor<List<SubscriptionIndicatorCategory>> indicatorCategoriesCaptor;

    private static final String EMAIL = "test@example.com";
    private static final List<String> COUNTRY_CODES = List.of("KR", "US");
    private static final List<Country> SUPPORTED_COUNTRIES = List.of(
            new Country("KR", "한국", "KRX", "🇰🇷"),
            new Country("US", "미국", "NYSE, NASDAQ", "🇺🇸")
    );

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(sut, "baseUrl", "http://localhost:8080");
    }

    @Nested
    @DisplayName("create() — 구독 생성")
    class Create {

        @Test
        @DisplayName("신규 이메일이면 구독을 생성하고 국가를 저장한다")
        void create_newEmail_savesSubscriptionAndCountries() {
            // given
            Command command = new Command(EMAIL, COUNTRY_CODES, List.of());
            Subscription savedSubscription = Subscription.builder()
                    .id(1L)
                    .email(EMAIL)
                    .calendarToken("token-uuid")
                    .build();

            given(getCountriesUseCase.getCountries()).willReturn(SUPPORTED_COUNTRIES);
            given(subscriptionPort.findByEmail(EMAIL)).willReturn(Optional.empty());
            given(subscriptionPort.save(any())).willReturn(savedSubscription);

            // when
            Result result = sut.create(command);

            // then
            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.calendarUrl()).isEqualTo("http://localhost:8080/api/calendar/token-uuid/subscribe");

            then(subscriptionPort).should().save(any(Subscription.class));
            then(subscriptionPort).should().saveCountries(any());
        }

        @Test
        @DisplayName("카테고리를 포함하면 indicatorCategories가 저장된다")
        void create_withCategories_savesIndicatorCategories() {
            // given
            List<IndicatorCategoryCommand> categories = List.of(
                    new IndicatorCategoryCommand(IndicatorCategory.INFLATION, Importance.HIGH)
            );
            Command command = new Command(EMAIL, COUNTRY_CODES, categories);
            Subscription savedSubscription = Subscription.builder()
                    .id(1L).email(EMAIL).calendarToken("token-uuid").build();

            given(getCountriesUseCase.getCountries()).willReturn(SUPPORTED_COUNTRIES);
            given(subscriptionPort.findByEmail(EMAIL)).willReturn(Optional.empty());
            given(subscriptionPort.save(any())).willReturn(savedSubscription);

            // when
            sut.create(command);

            // then
            then(subscriptionPort).should().saveIndicatorCategories(indicatorCategoriesCaptor.capture());
            assertThat(indicatorCategoriesCaptor.getValue()).hasSize(1);
            assertThat(indicatorCategoriesCaptor.getValue().get(0).getIndicatorCategory()).isEqualTo(IndicatorCategory.INFLATION);
            assertThat(indicatorCategoriesCaptor.getValue().get(0).getImpact()).isEqualTo(Importance.HIGH);
        }

        @Test
        @DisplayName("국가는 요청한 국가 코드 수만큼 저장된다")
        void create_savesCountriesMatchingCountryCodes() {
            // given
            Command command = new Command(EMAIL, COUNTRY_CODES, List.of());
            Subscription savedSubscription = Subscription.builder()
                    .id(1L).email(EMAIL).calendarToken("token-uuid").build();

            given(getCountriesUseCase.getCountries()).willReturn(SUPPORTED_COUNTRIES);
            given(subscriptionPort.findByEmail(EMAIL)).willReturn(Optional.empty());
            given(subscriptionPort.save(any())).willReturn(savedSubscription);

            // when
            sut.create(command);

            // then
            then(subscriptionPort).should().saveCountries(countriesCaptor.capture());
            assertThat(countriesCaptor.getValue()).hasSize(COUNTRY_CODES.size());
        }

        @Test
        @DisplayName("이미 구독 중인 이메일이면 DUPLICATE_SUBSCRIPTION 예외를 던진다")
        void create_activeEmail_throwsDuplicateSubscription() {
            // given
            Command command = new Command(EMAIL, COUNTRY_CODES, List.of());
            Subscription activeSubscription = Subscription.builder()
                    .id(1L).email(EMAIL).calendarToken("token-uuid").build();

            given(getCountriesUseCase.getCountries()).willReturn(SUPPORTED_COUNTRIES);
            given(subscriptionPort.findByEmail(EMAIL)).willReturn(Optional.of(activeSubscription));

            // when & then
            assertThatThrownBy(() -> sut.create(command))
                    .isInstanceOf(EcoSyncException.class)
                    .extracting(e -> ((EcoSyncException) e).getErrorCode())
                    .isEqualTo(ErrorCode.DUPLICATE_SUBSCRIPTION);

            then(subscriptionPort).should(never()).save(any());
        }

        @Test
        @DisplayName("소프트딜리트된 구독이면 복원 후 국가를 교체한다")
        void create_softDeletedEmail_restoresSubscription() {
            // given
            Command command = new Command(EMAIL, COUNTRY_CODES, List.of());
            Subscription deletedSubscription = Subscription.builder()
                    .id(1L).email(EMAIL).calendarToken("token-uuid").build();
            deletedSubscription.softDelete();

            Subscription restoredSubscription = Subscription.builder()
                    .id(1L).email(EMAIL).calendarToken("token-uuid").build();

            given(getCountriesUseCase.getCountries()).willReturn(SUPPORTED_COUNTRIES);
            given(subscriptionPort.findByEmail(EMAIL)).willReturn(Optional.of(deletedSubscription));
            given(subscriptionPort.save(deletedSubscription)).willReturn(restoredSubscription);

            // when
            Result result = sut.create(command);

            // then
            assertThat(deletedSubscription.isActive()).isTrue();
            assertThat(result.id()).isEqualTo(1L);

            then(subscriptionPort).should().deleteCountriesBySubscriptionId(1L);
            then(subscriptionPort).should().saveCountries(any());
        }

        @Test
        @DisplayName("지원하지 않는 국가 코드가 포함되면 UNSUPPORTED_COUNTRY 예외를 던진다")
        void create_unsupportedCountryCode_throwsUnsupportedCountry() {
            // given
            Command command = new Command(EMAIL, List.of("KR", "XX"), List.of());

            given(getCountriesUseCase.getCountries()).willReturn(SUPPORTED_COUNTRIES);

            // when & then
            assertThatThrownBy(() -> sut.create(command))
                    .isInstanceOf(EcoSyncException.class)
                    .extracting(e -> ((EcoSyncException) e).getErrorCode())
                    .isEqualTo(ErrorCode.UNSUPPORTED_COUNTRY);

            then(subscriptionPort).shouldHaveNoInteractions();
        }
    }

    @Nested
    @DisplayName("cancel() — 구독 취소")
    class Cancel {

        @Test
        @DisplayName("활성 구독이면 소프트딜리트 후 저장한다")
        void cancel_activeSubscription_softDeletesAndSaves() {
            // given
            Subscription subscription = Subscription.builder()
                    .id(1L).email(EMAIL).calendarToken("token-uuid").build();

            given(subscriptionPort.findById(1L)).willReturn(Optional.of(subscription));

            // when
            sut.cancel(1L);

            // then
            assertThat(subscription.isActive()).isFalse();
            then(subscriptionPort).should().save(subscription);
        }

        @Test
        @DisplayName("구독이 없으면 SUBSCRIPTION_NOT_FOUND 예외를 던진다")
        void cancel_notFound_throwsSubscriptionNotFound() {
            // given
            given(subscriptionPort.findById(1L)).willReturn(Optional.empty());

            // when & then
            assertThatThrownBy(() -> sut.cancel(1L))
                    .isInstanceOf(EcoSyncException.class)
                    .extracting(e -> ((EcoSyncException) e).getErrorCode())
                    .isEqualTo(ErrorCode.SUBSCRIPTION_NOT_FOUND);

            then(subscriptionPort).should(never()).save(any());
        }

        @Test
        @DisplayName("소프트딜리트된 구독이면 SUBSCRIPTION_NOT_FOUND 예외를 던진다")
        void cancel_softDeletedSubscription_throwsSubscriptionNotFound() {
            // given
            Subscription deletedSubscription = Subscription.builder()
                    .id(1L).email(EMAIL).calendarToken("token-uuid").build();
            deletedSubscription.softDelete();

            given(subscriptionPort.findById(1L)).willReturn(Optional.of(deletedSubscription));

            // when & then
            assertThatThrownBy(() -> sut.cancel(1L))
                    .isInstanceOf(EcoSyncException.class)
                    .extracting(e -> ((EcoSyncException) e).getErrorCode())
                    .isEqualTo(ErrorCode.SUBSCRIPTION_NOT_FOUND);

            then(subscriptionPort).should(never()).save(any());
        }
    }

    @Nested
    @DisplayName("update() — 구독 수정")
    class Update {

        @Test
        @DisplayName("활성 구독이 있으면 국가를 교체하고 결과를 반환한다")
        void update_activeSubscription_replacesCountries() {
            // given
            UpdateSubscriptionUseCase.Command command = new UpdateSubscriptionUseCase.Command(1L, COUNTRY_CODES, List.of());
            Subscription subscription = Subscription.builder()
                    .id(1L).email(EMAIL).calendarToken("token-uuid").build();

            given(getCountriesUseCase.getCountries()).willReturn(SUPPORTED_COUNTRIES);
            given(subscriptionPort.findById(1L)).willReturn(Optional.of(subscription));

            // when
            UpdateSubscriptionUseCase.Result result = sut.update(command);

            // then
            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.calendarUrl()).isEqualTo("http://localhost:8080/api/calendar/token-uuid/subscribe");

            then(subscriptionPort).should().deleteCountriesBySubscriptionId(1L);
            then(subscriptionPort).should().saveCountries(any());
        }

        @Test
        @DisplayName("국가는 요청한 국가 코드 수만큼 저장된다")
        void update_savesCountriesMatchingCountryCodes() {
            // given
            UpdateSubscriptionUseCase.Command command = new UpdateSubscriptionUseCase.Command(1L, COUNTRY_CODES, List.of());
            Subscription subscription = Subscription.builder()
                    .id(1L).email(EMAIL).calendarToken("token-uuid").build();

            given(getCountriesUseCase.getCountries()).willReturn(SUPPORTED_COUNTRIES);
            given(subscriptionPort.findById(1L)).willReturn(Optional.of(subscription));

            // when
            sut.update(command);

            // then
            then(subscriptionPort).should().saveCountries(countriesCaptor.capture());
            assertThat(countriesCaptor.getValue()).hasSize(COUNTRY_CODES.size());
        }

        @Test
        @DisplayName("구독이 없으면 SUBSCRIPTION_NOT_FOUND 예외를 던진다")
        void update_notFound_throwsSubscriptionNotFound() {
            // given
            UpdateSubscriptionUseCase.Command command = new UpdateSubscriptionUseCase.Command(1L, COUNTRY_CODES, List.of());

            given(getCountriesUseCase.getCountries()).willReturn(SUPPORTED_COUNTRIES);
            given(subscriptionPort.findById(1L)).willReturn(Optional.empty());

            // when & then
            assertThatThrownBy(() -> sut.update(command))
                    .isInstanceOf(EcoSyncException.class)
                    .extracting(e -> ((EcoSyncException) e).getErrorCode())
                    .isEqualTo(ErrorCode.SUBSCRIPTION_NOT_FOUND);

            then(subscriptionPort).should(never()).saveCountries(any());
        }

        @Test
        @DisplayName("소프트딜리트된 구독이면 SUBSCRIPTION_NOT_FOUND 예외를 던진다")
        void update_softDeletedSubscription_throwsSubscriptionNotFound() {
            // given
            UpdateSubscriptionUseCase.Command command = new UpdateSubscriptionUseCase.Command(1L, COUNTRY_CODES, List.of());
            Subscription deletedSubscription = Subscription.builder()
                    .id(1L).email(EMAIL).calendarToken("token-uuid").build();
            deletedSubscription.softDelete();

            given(getCountriesUseCase.getCountries()).willReturn(SUPPORTED_COUNTRIES);
            given(subscriptionPort.findById(1L)).willReturn(Optional.of(deletedSubscription));

            // when & then
            assertThatThrownBy(() -> sut.update(command))
                    .isInstanceOf(EcoSyncException.class)
                    .extracting(e -> ((EcoSyncException) e).getErrorCode())
                    .isEqualTo(ErrorCode.SUBSCRIPTION_NOT_FOUND);

            then(subscriptionPort).should(never()).saveCountries(any());
        }

        @Test
        @DisplayName("지원하지 않는 국가 코드가 포함되면 UNSUPPORTED_COUNTRY 예외를 던진다")
        void update_unsupportedCountryCode_throwsUnsupportedCountry() {
            // given
            UpdateSubscriptionUseCase.Command command = new UpdateSubscriptionUseCase.Command(1L, List.of("KR", "XX"), List.of());

            given(getCountriesUseCase.getCountries()).willReturn(SUPPORTED_COUNTRIES);

            // when & then
            assertThatThrownBy(() -> sut.update(command))
                    .isInstanceOf(EcoSyncException.class)
                    .extracting(e -> ((EcoSyncException) e).getErrorCode())
                    .isEqualTo(ErrorCode.UNSUPPORTED_COUNTRY);

            then(subscriptionPort).shouldHaveNoInteractions();
        }
    }

    @Nested
    @DisplayName("getByEmail() — 구독 재조회")
    class GetByEmail {

        private static final GetSubscriptionUseCase.Query QUERY = new GetSubscriptionUseCase.Query(EMAIL);

        @Test
        @DisplayName("활성 구독이 있으면 id, email, countryCodes, calendarUrl을 반환한다")
        void getByEmail_activeSubscription_returnsResult() {
            // given
            Subscription subscription = Subscription.builder()
                    .id(1L)
                    .email(EMAIL)
                    .calendarToken("token-uuid")
                    .build();

            List<SubscriptionCountry> countries = COUNTRY_CODES.stream()
                    .map(code -> (SubscriptionCountry) SubscriptionCountry.builder()
                            .subscriptionId(1L)
                            .countryCode(code)
                            .build())
                    .toList();

            given(subscriptionPort.findByEmail(EMAIL)).willReturn(Optional.of(subscription));
            given(subscriptionPort.findCountriesBySubscriptionId(1L)).willReturn(countries);
            given(subscriptionPort.findIndicatorCategoriesBySubscriptionId(1L)).willReturn(List.of());

            // when
            GetSubscriptionUseCase.Result result = sut.getByEmail(QUERY);

            // then
            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.email()).isEqualTo(EMAIL);
            assertThat(result.countryCodes()).containsExactlyElementsOf(COUNTRY_CODES);
            assertThat(result.indicatorCategories()).isEmpty();
            assertThat(result.calendarUrl()).isEqualTo("http://localhost:8080/api/calendar/token-uuid/subscribe");
        }

        @Test
        @DisplayName("구독이 없으면 SUBSCRIPTION_NOT_FOUND 예외를 던진다")
        void getByEmail_notFound_throwsSubscriptionNotFound() {
            // given
            given(subscriptionPort.findByEmail(EMAIL)).willReturn(Optional.empty());

            // when & then
            assertThatThrownBy(() -> sut.getByEmail(QUERY))
                    .isInstanceOf(EcoSyncException.class)
                    .extracting(e -> ((EcoSyncException) e).getErrorCode())
                    .isEqualTo(ErrorCode.SUBSCRIPTION_NOT_FOUND);

            then(subscriptionPort).should(never()).findCountriesBySubscriptionId(any());
        }

        @Test
        @DisplayName("소프트딜리트된 구독이면 SUBSCRIPTION_NOT_FOUND 예외를 던진다")
        void getByEmail_softDeletedSubscription_throwsSubscriptionNotFound() {
            // given
            Subscription deletedSubscription = Subscription.builder()
                    .id(1L).email(EMAIL).calendarToken("token-uuid").build();
            deletedSubscription.softDelete();

            given(subscriptionPort.findByEmail(EMAIL)).willReturn(Optional.of(deletedSubscription));

            // when & then
            assertThatThrownBy(() -> sut.getByEmail(QUERY))
                    .isInstanceOf(EcoSyncException.class)
                    .extracting(e -> ((EcoSyncException) e).getErrorCode())
                    .isEqualTo(ErrorCode.SUBSCRIPTION_NOT_FOUND);

            then(subscriptionPort).should(never()).findCountriesBySubscriptionId(any());
        }
    }
}
