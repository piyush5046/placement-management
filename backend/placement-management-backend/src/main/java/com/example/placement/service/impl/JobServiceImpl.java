package com.example.placement.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.placement.entity.Job;
import com.example.placement.repository.JobRepository;
import com.example.placement.security.Audit;
import com.example.placement.service.JobService;
import com.example.placement.service.NotificationService;

@Service
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final NotificationService notificationService;

    public JobServiceImpl(
            JobRepository jobRepository,
            NotificationService notificationService) {

        this.jobRepository = jobRepository;
        this.notificationService = notificationService;
    }

    @Override
    @Audit(action = "CREATE", entityType = "Job")
    @Transactional
    public Job createJob(Job job) {
        Job savedJob = jobRepository.save(job);
        notificationService.notifyStudentsOfNewJob(savedJob);
        return savedJob;
    }

    @Override
    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    @Override
    public Job getJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Job not found with id: " + id));
    }

    @Override
    public List<Job> searchByTitle(String jobTitle) {
        return jobRepository
                .findByJobTitleContainingIgnoreCase(jobTitle);
    }

    @Override
    public List<Job> searchByLocation(String location) {
        return jobRepository
                .findByLocationIgnoreCase(location);
    }

    @Override
    public List<Job> searchByCompany(String companyName) {
        return jobRepository
                .findByCompanyNameContainingIgnoreCase(companyName);
    }

    @Override
    @Audit(action = "UPDATE", entityType = "Job")
    public Job updateJob(Long id, Job jobDetails) {
        Job existingJob = getJobById(id);

        existingJob.setJobTitle(jobDetails.getJobTitle());
        existingJob.setCompanyName(jobDetails.getCompanyName());
        existingJob.setDescription(jobDetails.getDescription());
        existingJob.setLocation(jobDetails.getLocation());
        existingJob.setSalary(jobDetails.getSalary());
        existingJob.setRequiredSkills(
                jobDetails.getRequiredSkills());
        existingJob.setApplicationDeadline(
                jobDetails.getApplicationDeadline());

        return jobRepository.save(existingJob);
    }

    @Override
    @Audit(action = "DELETE", entityType = "Job")
    public void deleteJob(Long id) {
        Job job = getJobById(id);
        jobRepository.delete(job);
    }
}