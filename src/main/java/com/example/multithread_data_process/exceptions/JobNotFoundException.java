package com.example.multithread_data_process.exceptions;

public class JobNotFoundException extends RuntimeException {
    public JobNotFoundException() {
        super("Job Not found");
    }

    public JobNotFoundException(String message) {
        super(message);
    }
}
