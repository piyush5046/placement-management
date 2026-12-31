package com.example.placement.service;

import java.util.List;

import com.example.placement.entity.Assessment;

public interface AssessmentService {

    Assessment createAssessment(Assessment assessment, Long enrollmentId);

    List<Assessment> getAllAssessments();

    Assessment getAssessmentById(Long id);

    List<Assessment> getByEnrollment(Long enrollmentId);

    List<Assessment> getByResult(String result);

    Assessment updateAssessment(
            Long id, Assessment assessment, Long enrollmentId);

    void deleteAssessment(Long id);
}
