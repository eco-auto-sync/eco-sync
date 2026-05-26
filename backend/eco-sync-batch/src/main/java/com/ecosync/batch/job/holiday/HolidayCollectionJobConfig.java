package com.ecosync.batch.job.holiday;

import com.ecosync.application.port.out.FmpHolidayPort;
import com.ecosync.application.port.out.MarketHolidayPort;
import com.ecosync.domain.event.MarketHoliday;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class HolidayCollectionJobConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final JobOperator jobOperator;
    private final FmpHolidayPort fmpHolidayPort;
    private final MarketHolidayPort marketHolidayPort;

    @Value("${fmp.api-key}")
    private String fmpApiKey;

    private static final List<String> EXCHANGES =
            List.of("KSC", "NYSE", "JPX", "SHH", "HKSE", "LSE", "XETRA");

    @Bean
    public Job holidayCollectionJob() {
        return new JobBuilder("holidayCollectionJob", jobRepository)
                .start(holidayCollectionStep())
                .build();
    }

    @Bean
    public Step holidayCollectionStep() {
        return new StepBuilder("holidayCollectionStep", jobRepository)
                .<String, List<MarketHoliday>>chunk(1)
                .transactionManager(transactionManager)
                .reader(exchangeReader())
                .processor(holidayItemProcessor())
                .writer(holidayItemWriter())
                .build();
    }

    @Bean
    @StepScope
    public ItemReader<String> exchangeReader() {
        return new ListItemReader<>(EXCHANGES);
    }

    @Bean
    public HolidayItemProcessor holidayItemProcessor() {
        return new HolidayItemProcessor(fmpHolidayPort, fmpApiKey);
    }

    @Bean
    public HolidayItemWriter holidayItemWriter() {
        return new HolidayItemWriter(marketHolidayPort);
    }

    @Scheduled(cron = "0 0 2 1 * *")
    public void scheduleHolidayCollection() {
        try {
            JobParameters params = new JobParametersBuilder()
                    .addLocalDateTime("runAt", LocalDateTime.now())
                    .toJobParameters();
            jobOperator.start(holidayCollectionJob(), params);
        } catch (Exception e) {
            log.error("휴장일 수집 배치 실행 실패", e);
        }
    }
}
