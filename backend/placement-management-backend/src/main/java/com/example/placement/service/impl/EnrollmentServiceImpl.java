package com.example.placement.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.placement.entity.Batch;
import com.example.placement.entity.Enrollment;
import com.example.placement.entity.Student;
import com.example.placement.repository.BatchRepository;
import com.example.placement.repository.EnrollmentRepository;
import com.example.placement.repository.StudentRepository;
import com.example.placement.security.Audit;
import com.example.placement.service.EnrollmentService;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final BatchRepository batchRepository;

    public EnrollmentServiceImpl(
            EnrollmentRepository enrollmentRepository,
            StudentRepository studentRepository,
            BatchRepository batchRepository) {

        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.batchRepository = batchRepository;
    }

    @Override
    @Audit(action = "CREATE", entityType = "Enrollment")
    public Enrollment createEnrollment(
            Enrollment enrollment,
            Long studentId,
            Long batchId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Student not found with id: " + studentId));

        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Batch not found with id: " + batchId));

        enrollment.setStudent(student);
        enrollment.setBatch(batch);

        return enrollmentRepository.save(enrollment);
    }

    @Override
    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }

    @Override
    public Enrollment getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Enrollment not found with id: " + id));
    }

    @Override
    public List<Enrollment> getEnrollmentsByStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId);
    }

    @Override
    public List<Enrollment> getEnrollmentsByBatch(Long batchId) {
        return enrollmentRepository.findByBatchId(batchId);
    }

    @Override
    @Audit(action = "UPDATE", entityType = "Enrollment")
    public Enrollment updateEnrollment(
            Long id, Enrollment enrollmentDetails) {

        Enrollment existingEnrollment = getEnrollmentById(id);

        existingEnrollment.setEnrollmentDate(
                enrollmentDetails.getEnrollmentDate());

        existingEnrollment.setStatus(
                enrollmentDetails.getStatus());

        if (enrollmentDetails.getStudent() != null) {
            Long studentId = enrollmentDetails.getStudent().getId();

            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Student not found with id: " + studentId));

            existingEnrollment.setStudent(student);
        }

        if (enrollmentDetails.getBatch() != null) {
            Long batchId = enrollmentDetails.getBatch().getId();

            Batch batch = batchRepository.findById(batchId)
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Batch not found with id: " + batchId));

            existingEnrollment.setBatch(batch);
        }

        return enrollmentRepository.save(existingEnrollment);
    }

    @Override
    @Audit(action = "DELETE", entityType = "Enrollment")
    public void deleteEnrollment(Long id) {
        Enrollment enrollment = getEnrollmentById(id);
        enrollmentRepository.delete(enrollment);
    }
}
