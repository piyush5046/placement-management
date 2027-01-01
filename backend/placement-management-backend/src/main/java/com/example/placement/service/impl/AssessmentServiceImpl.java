package com.example.placement.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.placement.entity.Assessment;
import com.example.placement.entity.Enrollment;
import com.example.placement.repository.AssessmentRepository;
import com.example.placement.repository.EnrollmentRepository;
import com.example.placement.security.Audit;
import com.example.placement.service.AssessmentService;

@Service
public class AssessmentServiceImpl
        implements AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final EnrollmentRepository enrollmentRepository;

    public AssessmentServiceImpl(
            AssessmentRepository assessmentRepository,
            EnrollmentRepository enrollmentRepository) {

        this.assessmentRepository = assessmentRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Override
    @Audit(action = "CREATE", entityType = "Assessment")
    public Assessment createAssessment(
            Assessment assessment,
            Long enrollmentId) {

        Enrollment enrollment =
                enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() ->
                        new RuntimeException(
                            "Enrollment not found with id: "
                            + enrollmentId));

        assessment.setEnrollment(enrollment);

        return assessmentRepository.save(assessment);
    }

    @Override
    public List<Assessment> getAllAssessments() {
        return assessmentRepository.findAll();
    }

    @Override
    public Assessment getAssessmentById(Long id) {
        return assessmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                            "Assessment not found with id: " + id));
    }

    @Override
    public List<Assessment> getByEnrollment(
            Long enrollmentId) {

        return assessmentRepository
                .findByEnrollmentId(enrollmentId);
    }

    @Override
    public List<Assessment> getByResult(
            String result) {

        return assessmentRepository.findByResult(result);
    }

    @Override
    @Audit(action = "UPDATE", entityType = "Assessment")
    public Assessment updateAssessment(
            Long id,
            Assessment assessmentDetails,
            Long enrollmentId) {

        Assessment existingAssessment =
                getAssessmentById(id);

        existingAssessment.setAssessmentName(
                assessmentDetails.getAssessmentName());

        existingAssessment.setMarks(
                assessmentDetails.getMarks());

        existingAssessment.setTotalMarks(
                assessmentDetails.getTotalMarks());

        existingAssessment.setAssessmentDate(
                assessmentDetails.getAssessmentDate());

        existingAssessment.setResult(
                assessmentDetails.getResult());

        if (enrollmentId != null) {
            Enrollment enrollment =
                    enrollmentRepository.findById(enrollmentId)
                    .orElseThrow(() ->
                            new RuntimeException(
                                "Enrollment not found with id: "
                                + enrollmentId));

            existingAssessment.setEnrollment(enrollment);
        }

        return assessmentRepository.save(existingAssessment);
    }

    @Override
    @Audit(action = "DELETE", entityType = "Assessment")
    public void deleteAssessment(Long id) {
        Assessment assessment = getAssessmentById(id);
        assessmentRepository.delete(assessment);
    }
}
