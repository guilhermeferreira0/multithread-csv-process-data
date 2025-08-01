package com.example.multithread_data_process.jobs.winemag.step2;

import com.example.multithread_data_process.winemag.entity.WineSentiment;
import com.example.multithread_data_process.winemag.entity.Winemag;
import com.example.multithread_data_process.nlp.NLPAnalysis;
import com.example.multithread_data_process.winemag.repository.WineSentimentRepository;
import com.example.multithread_data_process.winemag.repository.WinemagRepository;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemStreamReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.data.RepositoryItemReader;
import org.springframework.batch.item.data.RepositoryItemWriter;
import org.springframework.batch.item.support.SynchronizedItemStreamReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.Collections;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;

@Configuration
public class WinemagStep2Batch {

    private final WinemagRepository winemagRepository;
    private final WineSentimentRepository wineSentimentRepository;
    private final NLPAnalysis analysis;

    @Autowired
    public WinemagStep2Batch(WinemagRepository winemagRepository, WineSentimentRepository wineSentimentRepository, NLPAnalysis analysis) {
        this.winemagRepository = winemagRepository;
        this.wineSentimentRepository = wineSentimentRepository;
        this.analysis = analysis;
    }

    @Bean
    public ItemStreamReader<Winemag> synchronizedReaderNLP() {
        SynchronizedItemStreamReader<Winemag> reader = new SynchronizedItemStreamReader<>();
        reader.setDelegate(readerNLP());
        return reader;
    }

    @Bean
    public RepositoryItemReader<Winemag> readerNLP() {
        RepositoryItemReader<Winemag> reader = new RepositoryItemReader<>();
        reader.setRepository(winemagRepository);
        reader.setMethodName("findAll");
        reader.setPageSize(50);
        reader.setSort(Collections.singletonMap("csvId", Sort.Direction.ASC));

        return reader;
    }

    @Bean
    @StepScope
    public WinemagToSentimentProcessor processorNLP() {
        return new WinemagToSentimentProcessor(analysis);
    }

    @Bean
    public ItemWriter<WineSentiment> writerNLP() {
        return wineSentimentRepository::saveAll;
    }

    @Bean
    public TaskExecutor taskExecutorNLP() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(12);
        executor.setQueueCapacity(500);
        executor.setAwaitTerminationSeconds(30);
        executor.setThreadNamePrefix("BATCH-THREAD-");
        executor.initialize();

        return executor;
    }
}
