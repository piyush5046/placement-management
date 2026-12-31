package com.example.placement.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.placement.dto.AssessmentRequest;
import com.example.placement.entity.Assessment;
import com.example.placement.service.AssessmentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/assessments")
@CrossOrigin(origins = "http://localhost:4200")
public class AssessmentController {

    private final AssessmentService assessmentService;

    public AssessmentController(
            AssessmentService assessmentService) {

        this.assessmentService = assessmentService;
    }

    @PostMapping
    public ResponseEntity<Assessment> createAssessment(
            @Valid @RequestBody AssessmentRequest request) {

        Assessment assessment = toEntity(request);

        Assessment savedAssessment =
                assessmentService.createAssessment(
                        assessment, request.getEnrollmentId());

        return new ResponseEntity<>(
                savedAssessment, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Assessment>>
            getAllAssessments() {

        return ResponseEntity.ok(
                assessmentService.getAllAssessments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Assessment> getAssessmentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                assessmentService.getAssessmentById(id));
    }

    @GetMapping("/enrollment/{enrollmentId}")
    public ResponseEntity<List<Assessment>>
            getByEnrollment(
                    @PathVariable Long enrollmentId) {

        return ResponseEntity.ok(
                assessmentService
                    .getByEnrollment(enrollmentId));
    }

    @GetMapping("/result/{result}")
    public ResponseEntity<List<Assessment>> getByResult(
            @PathVariable String result) {

        return ResponseEntity.ok(
                assessmentService.getByResult(result));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Assessment> updateAssessment(
            @PathVariable Long id,
            @Valid @RequestBody AssessmentRequest request) {

        Assessment assessment = toEntity(request);

        return ResponseEntity.ok(
                assessmentService.updateAssessment(
                        id, assessment, request.getEnrollmentId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAssessment(
            @PathVariable Long id) {

        assessmentService.deleteAssessment(id);

        return ResponseEntity.ok(
                "Assessment deleted successfully");
    }

    private Assessment toEntity(AssessmentRequest request) {
        Assessment assessment = new Assessment();
        assessment.setAssessmentName(request.getAssessmentName());
        assessment.setMarks(request.getMarks());
        assessment.setTotalMarks(request.getTotalMarks());
        assessment.setAssessmentDate(request.getAssessmentDate());
        assessment.setResult(request.getResult());
        return assessment;
    }
}
