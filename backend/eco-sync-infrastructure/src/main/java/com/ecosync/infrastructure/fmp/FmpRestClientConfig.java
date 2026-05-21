package com.ecosync.infrastructure.fmp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@ConditionalOnProperty(name = "fmp.enabled", havingValue = "true")
class FmpRestClientConfig {

    @Value("${fmp.base-url:https://financialmodelingprep.com}")
    private String baseUrl;

    @Bean
    public RestClient fmpRestClient() {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestInterceptor(new FmpLoggingInterceptor())
                .build();
    }
}
