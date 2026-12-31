package com.example.placement.controller;

import java.util.List;
import com.example.placement.dto.EnrollmentRequest;
import com.example.placement.dto.EnrollmentResponse;
import com.example.placement.entity.Enrollment;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.placement.security.CurrentUser;
import com.example.placement.service.EnrollmentService;

@RestController
@RequestMapping("/api/enrollments")
@CrossOrigin(origins = "http://localhost:4200")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    private final CurrentUser currentUser;

    public EnrollmentController(EnrollmentService enrollmentService,
            CurrentUser currentUser) {
        this.currentUser = currentUser;
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    public ResponseEntity<Enrollment> createEnrollment(
            @Valid @RequestBody EnrollmentRequest request) {

        Enrollment enrollment = new Enrollment();

        enrollment.setStatus(request.getStatus());

        Enrollment savedEnrollment =
                enrollmentService.createEnrollment(
                        enrollment,
                        request.getStudentId(),
                        request.getBatchId()
                );

        return ResponseEntity.ok(savedEnrollment);
    }

    @GetMapping
    public ResponseEntity<List<Enrollment>> getAllEnrollments() {
        return ResponseEntity.ok(
                enrollmentService.getAllEnrollments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Enrollment> getEnrollmentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                enrollmentService.getEnrollmentById(id));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<EnrollmentResponse>> getByStudent(
            @PathVariable Long studentId) {

        currentUser.requireAccessTo(studentId);

        List<EnrollmentResponse> response = enrollmentService
                .getEnrollmentsByStudent(studentId)
                .stream()
                .map(EnrollmentResponse::from)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/batch/{batchId}")
    public ResponseEntity<List<Enrollment>> getByBatch(
            @PathVariable Long batchId) {

        return ResponseEntity.ok(
                enrollmentService.getEnrollmentsByBatch(batchId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Enrollment> updateEnrollment(
            @PathVariable Long id,
            @RequestBody Enrollment enrollment) {

        return ResponseEntity.ok(
                enrollmentService.updateEnrollment(id, enrollment));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEnrollment(
            @PathVariable Long id) {

        enrollmentService.deleteEnrollment(id);

        return ResponseEntity.ok(
                "Enrollment deleted successfully");
    }
}
