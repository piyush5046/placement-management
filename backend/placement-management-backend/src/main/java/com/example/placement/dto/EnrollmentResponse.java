package com.example.placement.dto;

import java.time.LocalDate;

import com.example.placement.entity.Enrollment;

public record EnrollmentResponse(
        Long id,
        LocalDate enrollmentDate,
        String status,
        BatchSummary batch) {

    public static EnrollmentResponse from(Enrollment enrollment) {
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getEnrollmentDate(),
                enrollment.getStatus(),
                enrollment.getBatch() == null
                        ? null
                        : new BatchSummary(enrollment.getBatch().getBatchName()));
    }

    public record BatchSummary(String batchName) {
    }
}
