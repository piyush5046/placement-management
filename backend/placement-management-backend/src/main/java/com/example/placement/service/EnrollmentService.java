package com.example.placement.service;

import java.util.List;

import com.example.placement.entity.Enrollment;

public interface EnrollmentService {

	Enrollment createEnrollment(
	        Enrollment enrollment,
	        Long studentId,
	        Long batchId);

    List<Enrollment> getAllEnrollments();

    Enrollment getEnrollmentById(Long id);

    List<Enrollment> getEnrollmentsByStudent(Long studentId);

    List<Enrollment> getEnrollmentsByBatch(Long batchId);

    Enrollment updateEnrollment(Long id, Enrollment enrollment);

    void deleteEnrollment(Long id);
}