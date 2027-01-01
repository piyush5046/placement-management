package com.example.placement.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.placement.dto.JobApplicationRequest;
import com.example.placement.dto.JobApplicationStatusRequest;
import com.example.placement.entity.JobApplication;
import com.example.placement.security.CurrentUser;
import com.example.placement.service.JobApplicationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "http://localhost:4200")
public class JobApplicationController {

    private final JobApplicationService applicationService;

    private final CurrentUser currentUser;

    public JobApplicationController(
            JobApplicationService applicationService,
            CurrentUser currentUser) {

        this.currentUser = currentUser;

        this.applicationService = applicationService;
    }

    @PostMapping
    public ResponseEntity<JobApplication>
            createApplication(
                    @Valid @RequestBody JobApplicationRequest request) {

        JobApplication application = toEntity(request);

        Long studentId = request.getStudentId();

        // Students apply as themselves and cannot choose the status.
        if (currentUser.isStudent()) {
            studentId = currentUser.studentId();
            application.setStatus("APPLIED");
        }

        JobApplication savedApplication =
                applicationService
                    .createApplication(
                            application,
                            studentId,
                            request.getJobId());

        return new ResponseEntity<>(
                savedApplication, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<JobApplication>>
            getAllApplications() {

        return ResponseEntity.ok(
                ownOnly(applicationService.getAllApplications()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobApplication>
            getApplicationById(
                    @PathVariable Long id) {

        JobApplication application =
                applicationService.getApplicationById(id);
        currentUser.requireAccessTo(application.getStudent().getId());

        return ResponseEntity.ok(application);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<JobApplication>>
            getByStudent(
                    @PathVariable Long studentId) {

        currentUser.requireAccessTo(studentId);

        return ResponseEntity.ok(
                applicationService.getByStudent(studentId));
    }

    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<JobApplication>>
            getByJob(@PathVariable Long jobId) {

        return ResponseEntity.ok(
                ownOnly(applicationService.getByJob(jobId)));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<JobApplication>>
            getByStatus(@PathVariable String status) {

        return ResponseEntity.ok(
                ownOnly(applicationService.getByStatus(status)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobApplication>
            updateApplication(
                    @PathVariable Long id,
                    @Valid @RequestBody JobApplicationRequest request) {

        JobApplication application = toEntity(request);

        Long studentId = request.getStudentId();
        Long jobId = request.getJobId();

        // Students may edit their own application, but not its owner, job or status.
        if (currentUser.isStudent()) {
            JobApplication existing = applicationService.getApplicationById(id);
            currentUser.requireAccessTo(existing.getStudent().getId());
            application.setStatus(existing.getStatus());
            application.setApplicationDate(existing.getApplicationDate());
            studentId = null;
            jobId = null;
        }

        return ResponseEntity.ok(
                applicationService.updateApplication(
                        id, application, studentId, jobId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<JobApplication> updateApplicationStatus(
            @PathVariable Long id,
            @Valid @RequestBody JobApplicationStatusRequest request) {

        return ResponseEntity.ok(
                applicationService.updateApplicationStatus(
                        id, request.status()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteApplication(
            @PathVariable Long id) {

        if (currentUser.isStudent()) {
            currentUser.requireAccessTo(applicationService
                    .getApplicationById(id).getStudent().getId());
        }

        applicationService.deleteApplication(id);

        return ResponseEntity.ok(
                "Job application deleted successfully");
    }

    private List<JobApplication> ownOnly(List<JobApplication> applications) {
        if (!currentUser.isStudent()) {
            return applications;
        }
        Long own = currentUser.studentId();
        return applications.stream()
                .filter(a -> own.equals(a.getStudent().getId()))
                .toList();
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
