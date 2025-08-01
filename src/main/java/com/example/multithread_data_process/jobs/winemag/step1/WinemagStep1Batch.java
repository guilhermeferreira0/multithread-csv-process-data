package com.example.multithread_data_process.jobs.winemag.step1;

import com.example.multithread_data_process.winemag.entity.Winemag;
import com.example.multithread_data_process.winemag.repository.WinemagRepository;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemStreamReader;
import org.springframework.batch.item.data.RepositoryItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.batch.item.support.SynchronizedItemStreamReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class WinemagStep1Batch {

    private final WinemagRepository winemagRepository;

    public WinemagStep1Batch(WinemagRepository winemagRepository) {
        this.winemagRepository = winemagRepository;
    }

    @Bean
    public ItemStreamReader<Winemag> synchronizedReader() {
        SynchronizedItemStreamReader<Winemag> reader = new SynchronizedItemStreamReader<>();
        reader.setDelegate(reader());
        return reader;
    }

    @Bean
    public FlatFileItemReader<Winemag> reader() {
        FlatFileItemReader<Winemag> reader = new FlatFileItemReader<>();
        reader.setResource(new FileSystemResource("src/main/resources/files/winemag-data-130k-v2.csv"));
        reader.setName("csvReader");
        reader.setLinesToSkip(1);
        reader.setLineMapper(lineMapper());

        return reader;
    }

    private LineMapper<Winemag> lineMapper() {
        DefaultLineMapper<Winemag> lineMapper = new DefaultLineMapper<>();
        String[] names = {"csvId","country","description","designation","points","price","province","region_1","region_2","taster_name","taster_twitter_handle","title","variety","winery"};

        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setDelimiter(",");
        tokenizer.setQuoteCharacter('"');
        tokenizer.setStrict(false);
        tokenizer.setNames(names);

        BeanWrapperFieldSetMapper<Winemag> fieldSetMapper = new BeanWrapperFieldSetMapper<>();
        fieldSetMapper.setTargetType(Winemag.class);

        lineMapper.setLineTokenizer(tokenizer);
        lineMapper.setFieldSetMapper(fieldSetMapper);

        return lineMapper;
    }

    @Bean
    @StepScope
    public CustomerProcessor processor() {
        return new CustomerProcessor();
    }

    @Bean
    public RepositoryItemWriter<Winemag> writer() {
        RepositoryItemWriter<Winemag> writer = new RepositoryItemWriter<>();
        writer.setRepository(winemagRepository);
        writer.setMethodName("save");
        return writer;
    }

    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(12);
        executor.setQueueCapacity(1000);
        executor.setThreadNamePrefix("BATCH-THREAD-");
        executor.initialize();
        return executor;
    }
}
