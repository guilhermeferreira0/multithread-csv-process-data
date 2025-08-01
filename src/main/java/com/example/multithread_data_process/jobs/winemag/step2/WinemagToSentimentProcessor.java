package com.example.multithread_data_process.jobs.winemag.step2;

import com.example.multithread_data_process.winemag.entity.WineSentiment;
import com.example.multithread_data_process.winemag.entity.Winemag;
import com.example.multithread_data_process.nlp.NLPAnalysis;
import com.example.multithread_data_process.nlp.NLPDTO;
import edu.stanford.nlp.pipeline.CoreDocument;
import org.springframework.batch.core.*;
import org.springframework.batch.item.ItemProcessor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class WinemagToSentimentProcessor implements ItemProcessor<Winemag, WineSentiment>, StepExecutionListener {

    private final NLPAnalysis nlpAnalysis;
    private JobExecution jobExecution;
    private StepExecution stepExecution;
    private final Map<String, WineSentiment> cache = new ConcurrentHashMap<>();

    public WinemagToSentimentProcessor(NLPAnalysis nlpAnalysis) {
        this.nlpAnalysis = nlpAnalysis;
    }

    @Override
    public void beforeStep(StepExecution stepExecution) {
//        if (jobExecution.getStatus() == BatchStatus.COMPLETED) {
//            Thread.currentThread().interrupt();
//        }
//
//        if (jobExecution.getStatus() == BatchStatus.STOPPING || jobExecution.getStatus() == BatchStatus.STOPPED) {
//            Thread.currentThread().interrupt();
//        }

        this.jobExecution = stepExecution.getJobExecution();
        this.stepExecution = stepExecution;
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        return null;
    }

    @Override
    public WineSentiment process(Winemag item) throws Exception {
        if (Thread.currentThread().isInterrupted()) {
            throw new InterruptedException("Thread interrupted");
        }

        if (stepExecution != null && stepExecution.isTerminateOnly()) {
            throw new InterruptedException("Job execution stopped");
        }

        if (stepExecution != null && stepExecution.getStatus() == BatchStatus.COMPLETED) {
            throw new RuntimeException("Job execution completed");
        }

        if (stepExecution != null && stepExecution.getStatus() == BatchStatus.FAILED) {
            throw new RuntimeException("Job execution failed");
        }

        String description = item.getDescription();

        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Descrição do vinho está vazia ou nula");
        }

        // Verifica e utiliza cache
        WineSentiment cached = cache.get(description);
        if (cached != null) {
            System.out.println(Thread.currentThread().getName() + " reutilizando NLP ID: " + item.getCsvId());
            return cached;
        }

        System.out.println(Thread.currentThread().getName() + " processando NLP ID: " + item.getCsvId());

        CoreDocument coreDocument = new CoreDocument(item.getDescription());
        NLPDTO sentiment = nlpAnalysis.calculateSentiment(coreDocument);
        double classification = nlpAnalysis.calculateSimilarity(coreDocument);

        WineSentiment wineSentiment = new WineSentiment();
        wineSentiment.setSentimentScore(sentiment.getScore());
        wineSentiment.setSentimentLabel(sentiment.getName());
        wineSentiment.setWineReview(item);
        wineSentiment.setClassificationScore(classification);

        cache.put(description, wineSentiment);

        return wineSentiment;
    }
}
