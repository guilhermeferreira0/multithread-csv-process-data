package com.example.multithread_data_process.winemag.repository;

import com.example.multithread_data_process.winemag.entity.WineSentiment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WineSentimentRepository extends JpaRepository<WineSentiment, Long> {
}
