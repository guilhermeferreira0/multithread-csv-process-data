package com.example.multithread_data_process.jobs.winemag.step1;


import com.example.multithread_data_process.winemag.entity.Winemag;
import org.springframework.batch.core.*;
import org.springframework.batch.item.ItemProcessor;

public class CustomerProcessor implements ItemProcessor<Winemag, Winemag>, StepExecutionListener {

    private JobExecution jobExecution;

    @Override
    public void beforeStep(StepExecution stepExecution) {
        this.jobExecution = stepExecution.getJobExecution();
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        return ExitStatus.COMPLETED;
    }

    @Override
    public Winemag process(Winemag item) throws Exception {

        if (Thread.currentThread().isInterrupted()) {
            throw new InterruptedException("Thread interrupted");
        }

        if (jobExecution != null && jobExecution.getStatus().equals(BatchStatus.STOPPED) || jobExecution.getStatus().equals(BatchStatus.STOPPING)) {
            throw new InterruptedException("Job execution stopped");
        }

        if (jobExecution.getStatus().equals(BatchStatus.FAILED)) {
            throw new RuntimeException("Job execution failed");
        }

        System.out.println(Thread.currentThread().getName() + "processando CSV ID: " + item.getCsvId());
        return  item;
    }
}
