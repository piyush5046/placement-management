package com.example.placement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.placement.entity.Assessment;

public interface AssessmentRepository
        extends JpaRepository<Assessment, Long> {

    List<Assessment> findByEnrollmentId(Long enrollmentId);

    List<Assessment> findByResult(String result);
}