package com.example.placement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.placement.entity.Batch;

public interface BatchRepository extends JpaRepository<Batch, Long> {

    List<Batch> findByCourseId(Long courseId);
}