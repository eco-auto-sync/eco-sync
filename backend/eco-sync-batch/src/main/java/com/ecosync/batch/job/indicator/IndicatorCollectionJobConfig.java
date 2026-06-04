package com.ecosync.batch.job.indicator;

import com.ecosync.application.port.out.EconomicIndicatorPort;
import com.ecosync.application.port.out.FmpEconomicIndicatorPort;
import com.ecosync.domain.event.EconomicIndicator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class IndicatorCollectionJobConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final JobOperator jobOperator;
    private final FmpEconomicIndicatorPort fmpEconomicIndicatorPort;
    private final EconomicIndicatorPort economicIndicatorPort;

    @Value("${fmp.api-key}")
    private String fmpApiKey;

    private static final List<String> COUNTRIES =
            List.of("US", "KR", "JP", "CN", "HK", "GB", "DE");

    @Bean
    public Job indicatorCollectionJob() {
        return new JobBuilder("indicatorCollectionJob", jobRepository)
                .start(indicatorCollectionStep())
                .build();
    }

    @Bean
    public Step indicatorCollectionStep() {
        return new StepBuilder("indicatorCollectionStep", jobRepository)
                .<String, List<EconomicIndicator>>chunk(1)
                .transactionManager(transactionManager)
                .reader(countryReader())
                .processor(indicatorItemProcessor())
                .writer(indicatorItemWriter())
                .build();
    }

    @Bean
    @StepScope
    public ItemReader<String> countryReader() {
        return new ListItemReader<>(COUNTRIES);
    }

    @Bean
    public IndicatorItemProcessor indicatorItemProcessor() {
        return new IndicatorItemProcessor(fmpEconomicIndicatorPort, fmpApiKey);
    }

    @Bean
    public IndicatorItemWriter indicatorItemWriter() {
        return new IndicatorItemWriter(economicIndicatorPort);
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void scheduleIndicatorCollection() {
        try {
            JobParameters params = new JobParametersBuilder()
                    .addLocalDateTime("runAt", LocalDateTime.now())
                    .toJobParameters();
            jobOperator.start(indicatorCollectionJob(), params);
        } catch (Exception e) {
            log.error("경제지표 수집 배치 실행 실패", e);
        }
    }
}
