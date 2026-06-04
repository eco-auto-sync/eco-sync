package com.ecosync.batch.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class BatchJobController {

    private final JobOperator jobOperator;
    private final Job holidayCollectionJob;
    private final Job indicatorCollectionJob;

    @PostMapping("/holiday")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void triggerHolidayCollection() throws Exception {
        JobParameters params = new JobParametersBuilder()
                .addLocalDateTime("runAt", LocalDateTime.now())
                .toJobParameters();
        jobOperator.start(holidayCollectionJob, params);
    }

    @PostMapping("/indicator")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void triggerIndicatorCollection() throws Exception {
        JobParameters params = new JobParametersBuilder()
                .addLocalDateTime("runAt", LocalDateTime.now())
                .toJobParameters();
        jobOperator.start(indicatorCollectionJob, params);
    }

}
