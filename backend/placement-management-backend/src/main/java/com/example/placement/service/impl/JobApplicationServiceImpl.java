package com.example.placement.service.impl;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.placement.entity.Job;
import com.example.placement.entity.JobApplication;
import com.example.placement.entity.Student;
import com.example.placement.repository.JobApplicationRepository;
import com.example.placement.repository.JobRepository;
import com.example.placement.repository.StudentRepository;
import com.example.placement.security.Audit;
import com.example.placement.service.JobApplicationService;
import com.example.placement.service.NotificationService;

@Service
public class JobApplicationServiceImpl
        implements JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;
    private final NotificationService notificationService;

    public JobApplicationServiceImpl(
            JobApplicationRepository applicationRepository,
            StudentRepository studentRepository,
            JobRepository jobRepository,
            NotificationService notificationService) {

        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.jobRepository = jobRepository;
        this.notificationService = notificationService;
    }

    @Override
    @Audit(action = "CREATE", entityType = "JobApplication")
    public JobApplication createApplication(
            JobApplication application,
            Long studentId,
            Long jobId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new RuntimeException(
                            "Student not found with id: "
                            + studentId));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new RuntimeException(
                            "Job not found with id: " + jobId));

        application.setStudent(student);
        application.setJob(job);

        return applicationRepository.save(application);
    }

    @Override
    public List<JobApplication> getAllApplications() {
        return applicationRepository.findAll();
    }

    @Override
    public JobApplication getApplicationById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                            "Application not found with id: " + id));
    }

    @Override
    public List<JobApplication> getByStudent(
            Long studentId) {

        return applicationRepository.findByStudentId(studentId);
    }

    @Override
    public List<JobApplication> getByJob(Long jobId) {
        return applicationRepository.findByJobId(jobId);
    }

    @Override
    public List<JobApplication> getByStatus(
            String status) {

        return applicationRepository.findByStatus(status);
    }

    @Override
    @Audit(action = "UPDATE", entityType = "JobApplication")
    @Transactional
    public JobApplication updateApplication(
            Long id,
            JobApplication applicationDetails,
            Long studentId,
            Long jobId) {

        JobApplication existingApplication =
                getApplicationById(id);
        String previousStatus = existingApplication.getStatus();

        existingApplication.setApplicationDate(
                applicationDetails.getApplicationDate());

        existingApplication.setStatus(
                applicationDetails.getStatus());

        existingApplication.setResumeUrl(
                applicationDetails.getResumeUrl());

        existingApplication.setCoverLetter(
                applicationDetails.getCoverLetter());

        if (studentId != null) {
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() ->
                            new RuntimeException(
                                "Student not found with id: "
                                + studentId));

            existingApplication.setStudent(student);
        }

        if (jobId != null) {
            Job job = jobRepository.findById(jobId)
                    .orElseThrow(() ->
                            new RuntimeException(
                                "Job not found with id: " + jobId));

            existingApplication.setJob(job);
        }

        JobApplication savedApplication =
                applicationRepository.save(existingApplication);
        if (!Objects.equals(previousStatus, savedApplication.getStatus())) {
            notificationService.notifyApplicationStatusChanged(
                    savedApplication);
        }
        return savedApplication;
    }

    @Override
    @Audit(action = "UPDATE", entityType = "JobApplication")
    @Transactional
    public JobApplication updateApplicationStatus(Long id, String status) {
        JobApplication application = getApplicationById(id);
        String previousStatus = application.getStatus();
        if (Objects.equals(previousStatus, status)) {
            return application;
        }

        application.setStatus(status);
        JobApplication savedApplication =
                applicationRepository.save(application);
        notificationService.notifyApplicationStatusChanged(
                savedApplication);
        return savedApplication;
    }

    @Override
    @Audit(action = "DELETE", entityType = "JobApplication")
    public void deleteApplication(Long id) {
        JobApplication application =
                getApplicationById(id);

        applicationRepository.delete(application);
    }
}
