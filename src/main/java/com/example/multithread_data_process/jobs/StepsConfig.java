package com.example.multithread_data_process.jobs;

import com.example.multithread_data_process.jobs.winemag.step1.CustomerProcessor;
import com.example.multithread_data_process.jobs.winemag.step2.WinemagToSentimentProcessor;
import com.example.multithread_data_process.winemag.entity.WineSentiment;
import com.example.multithread_data_process.winemag.entity.Winemag;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemStreamReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.data.RepositoryItemWriter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class StepsConfig {
    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;

    public StepsConfig(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        this.jobRepository = jobRepository;
        this.transactionManager = transactionManager;
    }

    @Bean
    public Step processCSV(
            @Qualifier("synchronizedReader") ItemStreamReader<Winemag> synchronizedReader,
            @Qualifier("writer") RepositoryItemWriter<Winemag> writer,
            @Qualifier("processor") CustomerProcessor processor,
            @Qualifier("taskExecutor") TaskExecutor taskExecutor
    ) {
        return new StepBuilder("STEP-PROCESS-CSV-BATCH", jobRepository)
                .<Winemag, Winemag>chunk(200, transactionManager)
                .reader(synchronizedReader)
                .processor(processor)
                .writer(writer)
                .taskExecutor(taskExecutor)
                .listener(processor)
                .build();
    }

    @Bean
    public Step processNLP(
            @Qualifier("synchronizedReaderNLP") ItemStreamReader<Winemag> synchronizedReader,
            @Qualifier("writerNLP") ItemWriter<WineSentiment> writer,
            @Qualifier("processorNLP") WinemagToSentimentProcessor processor,
            @Qualifier("taskExecutorNLP") TaskExecutor taskExecutor
    ) {
        return new StepBuilder("STEP-PROCESS-NLP-BATCH", jobRepository)
                .<Winemag, WineSentiment>chunk(50, transactionManager)
                .reader(synchronizedReader)
                .processor(processor)
                .writer(writer)
                .taskExecutor(taskExecutor)
                .listener(processor)
                .build();
    }
}
