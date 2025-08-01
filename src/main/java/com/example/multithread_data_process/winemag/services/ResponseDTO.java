package com.example.multithread_data_process.winemag.services;

import org.springframework.http.HttpStatus;

import java.util.Map;

public record ResponseDTO<K, V>(
        HttpStatus status,
        Map<K, V> body
) {
}
