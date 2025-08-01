package com.example.multithread_data_process.winemag.repository;

import com.example.multithread_data_process.winemag.entity.Winemag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.io.Serializable;

public interface WinemagRepository extends JpaRepository<Winemag, Serializable> {
}
