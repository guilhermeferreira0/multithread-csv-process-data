package com.example.multithread_data_process.winemag.services;

import com.example.multithread_data_process.exceptions.JobNotFoundException;
import org.springframework.batch.core.*;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.*;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class WinemagService {

    private final JobLauncher jobLauncher;
    private final Job importJob;
    private final JobExplorer jobExplorer;
    private final JobOperator jobOperator;
    private final JobRepository jobRepository;

    @Autowired
    public WinemagService(JobLauncher jobLauncher, Job importJob, JobExplorer jobExplorer, JobOperator jobOperator, JobRepository jobRepository) {
        this.jobLauncher = jobLauncher;
        this.importJob = importJob;
        this.jobExplorer = jobExplorer;
        this.jobOperator = jobOperator;
        this.jobRepository = jobRepository;
    }

    public JobExecution findJobExecutionByIdAndName(Long id, String jobName) {
        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("id", id)
                .addString("jobName", jobName)
                .toJobParameters();

        JobInstance lastInstance = jobExplorer.getJobInstance(jobName, jobParameters);

        if (lastInstance == null) throw new JobNotFoundException();

        List<JobExecution> jobExecutions = jobExplorer.getJobExecutions(lastInstance);

        //                .filter(exec -> exec.getStatus() == BatchStatus.FAILED || exec.getStatus() == BatchStatus.STOPPED)
        return jobExecutions.stream().max(Comparator.comparing(JobExecution::getCreateTime))
                .orElseThrow(JobNotFoundException::new);
    }

    @Async
    public void startJobAsync(Long id, String jobName) {
        List<JobInstance> jobInstances = jobExplorer.getJobInstances(jobName, 0, 5);

        for (JobInstance jobInstance : jobInstances) {
            JobExecution jobExecution = jobExplorer.getJobExecution(jobInstance.getId());

            assert jobExecution != null;
            if (jobExecution.isRunning()) {
                throw new RuntimeException("Job already running");
            }
        }

        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("id", id)
                .addString("jobName", jobName)
                .toJobParameters();

        try {
            jobLauncher.run(importJob, jobParameters);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public ResponseDTO<String, Object> getStatus(Long id, String jobName) {
        JobExecution jobExecution = this.findJobExecutionByIdAndName(id, jobName);

        Map<String, Object> body = new HashMap<>();
        body.put("status", jobExecution.getStatus());
        body.put("startTime", jobExecution.getStartTime());
        body.put("endTime", jobExecution.getEndTime());

        List<Map<String, Object>> steps = new ArrayList<>();

        for (StepExecution step : jobExecution.getStepExecutions()) {
            Map<String, Object> stepStatus = new HashMap<>();
            stepStatus.put("stepName", step.getStepName());
            stepStatus.put("readCount", step.getReadCount());
            stepStatus.put("writeCount", step.getWriteCount());
            stepStatus.put("startTime", step.getStartTime());
            stepStatus.put("endTime", step.getEndTime());
            stepStatus.put("status", step.getStatus());
            stepStatus.put("failure", step.getFailureExceptions());
            steps.add(stepStatus);
        }

        body.put("steps", steps);

        return new ResponseDTO<>(
                HttpStatus.ACCEPTED,
                body
        );
    }

    public void stopJob(Long id, String jobName) {
        JobExecution jobExecution = this.findJobExecutionByIdAndName(id, jobName);

        try {
            jobOperator.stop(jobExecution.getId());
        } catch (NoSuchJobExecutionException e) {
            throw new RuntimeException(e);
        } catch (JobExecutionNotRunningException e) {
            throw new RuntimeException(e);
        }
    }

    @Async
    public void retryJob(Long id, String jobName) {
        JobExecution jobExecution = this.findJobExecutionByIdAndName(id, jobName);

        try {
            jobOperator.restart(jobExecution.getId());
        }
        catch (JobInstanceAlreadyCompleteException | NoSuchJobExecutionException | NoSuchJobException |
               JobRestartException | JobParametersInvalidException e) {
            throw new RuntimeException(e);
        }
    }
}
