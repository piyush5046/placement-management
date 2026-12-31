package com.example.placement.service;

import java.util.List;

import com.example.placement.entity.Job;

public interface JobService {

    Job createJob(Job job);

    List<Job> getAllJobs();

    Job getJobById(Long id);

    List<Job> searchByTitle(String jobTitle);

    List<Job> searchByLocation(String location);

    List<Job> searchByCompany(String companyName);

    Job updateJob(Long id, Job job);

    void deleteJob(Long id);
}