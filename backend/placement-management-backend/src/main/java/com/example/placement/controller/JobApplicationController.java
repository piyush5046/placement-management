package com.example.placement.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.placement.dto.JobApplicationRequest;
import com.example.placement.entity.JobApplication;
import com.example.placement.service.JobApplicationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "http://localhost:4200")
public class JobApplicationController {

    private final JobApplicationService applicationService;

    public JobApplicationController(
            JobApplicationService applicationService) {

        this.applicationService = applicationService;
    }

    @PostMapping
    public ResponseEntity<JobApplication>
            createApplication(
                    @Valid @RequestBody JobApplicationRequest request) {

        JobApplication application = toEntity(request);

        JobApplication savedApplication =
                applicationService
                    .createApplication(
                            application,
                            request.getStudentId(),
                            request.getJobId());

        return new ResponseEntity<>(
                savedApplication, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<JobApplication>>
            getAllApplications() {

        return ResponseEntity.ok(
                applicationService.getAllApplications());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobApplication>
            getApplicationById(
                    @PathVariable Long id) {

        return ResponseEntity.ok(
                applicationService.getApplicationById(id));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<JobApplication>>
            getByStudent(
                    @PathVariable Long studentId) {

        return ResponseEntity.ok(
                applicationService.getByStudent(studentId));
    }

    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<JobApplication>>
            getByJob(@PathVariable Long jobId) {

        return ResponseEntity.ok(
                applicationService.getByJob(jobId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<JobApplication>>
            getByStatus(@PathVariable String status) {

        return ResponseEntity.ok(
                applicationService.getByStatus(status));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobApplication>
            updateApplication(
                    @PathVariable Long id,
                    @Valid @RequestBody JobApplicationRequest request) {

        JobApplication application = toEntity(request);

        return ResponseEntity.ok(
                applicationService.updateApplication(
                        id,
                        application,
                        request.getStudentId(),
                        request.getJobId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteApplication(
            @PathVariable Long id) {

        applicationService.deleteApplication(id);

        return ResponseEntity.ok(
                "Job application deleted successfully");
    }

    private JobApplication toEntity(JobApplicationRequest request) {
        JobApplication application = new JobApplication();
        application.setApplicationDate(request.getApplicationDate());
        application.setStatus(request.getStatus());
        application.setResumeUrl(request.getResumeUrl());
        application.setCoverLetter(request.getCoverLetter());
        return application;
    }
}
