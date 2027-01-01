package com.example.placement.service;

import java.util.List;

import com.example.placement.entity.JobApplication;

public interface JobApplicationService {

    JobApplication createApplication(
            JobApplication application,
            Long studentId,
            Long jobId);

    List<JobApplication> getAllApplications();

    JobApplication getApplicationById(Long id);

    List<JobApplication> getByStudent(Long studentId);

    List<JobApplication> getByJob(Long jobId);

    List<JobApplication> getByStatus(String status);

    JobApplication updateApplication(
            Long id,
            JobApplication application,
            Long studentId,
            Long jobId);

    JobApplication updateApplicationStatus(Long id, String status);

    void deleteApplication(Long id);
}
