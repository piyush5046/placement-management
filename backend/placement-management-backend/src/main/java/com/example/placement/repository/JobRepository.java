package com.example.placement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.placement.entity.Job;

public interface JobRepository
        extends JpaRepository<Job, Long> {

    List<Job> findByLocationIgnoreCase(String location);

    List<Job> findByCompanyNameContainingIgnoreCase(
            String companyName);

    List<Job> findByJobTitleContainingIgnoreCase(
            String jobTitle);
}