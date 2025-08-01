package com.example.multithread_data_process;

import com.example.multithread_data_process.nlp.NLPAnalysis;
import com.example.multithread_data_process.nlp.Pipeline;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class MultithreadDataProcessApplication {

	public static void main(String[] args) {
		SpringApplication.run(MultithreadDataProcessApplication.class, args);
	}

}
