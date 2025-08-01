package com.example.multithread_data_process.config;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
@EnableBatchProcessing
public class SpringBatchConfig {

    private final JobRepository jobRepository;

    public SpringBatchConfig(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Bean
    public Job CSV_BATCH_JOB(
            @Qualifier("processCSV") Step processCSV,
            @Qualifier("processNLP") Step processNLP
    ) {
        return new JobBuilder("CSV_BATCH_JOB", jobRepository)
                .start(processCSV)
                .next(processNLP)
                .build();
    }
}
