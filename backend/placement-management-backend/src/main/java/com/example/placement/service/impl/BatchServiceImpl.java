package com.example.placement.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.placement.entity.Batch;
import com.example.placement.entity.Course;
import com.example.placement.repository.BatchRepository;
import com.example.placement.repository.CourseRepository;
import com.example.placement.security.Audit;
import com.example.placement.service.BatchService;

@Service
public class BatchServiceImpl implements BatchService {

    private final BatchRepository batchRepository;
    private final CourseRepository courseRepository;

    public BatchServiceImpl(BatchRepository batchRepository,
                            CourseRepository courseRepository) {
        this.batchRepository = batchRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    @Audit(action = "CREATE", entityType = "Batch")
    public Batch createBatch(Batch batch) {
        Long courseId = batch.getCourse().getId();

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() ->
                        new RuntimeException("Course not found with id: " + courseId));

        batch.setCourse(course);

        return batchRepository.save(batch);
    }

    @Override
    public List<Batch> getAllBatches() {
        return batchRepository.findAll();
    }

    @Override
    public Batch getBatchById(Long id) {
        return batchRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Batch not found with id: " + id));
    }

    @Override
    public List<Batch> getBatchesByCourse(Long courseId) {
        return batchRepository.findByCourseId(courseId);
    }

    @Override
    @Audit(action = "UPDATE", entityType = "Batch")
    public Batch updateBatch(Long id, Batch batchDetails) {
        Batch existingBatch = getBatchById(id);

        existingBatch.setBatchName(batchDetails.getBatchName());
        existingBatch.setStartDate(batchDetails.getStartDate());
        existingBatch.setEndDate(batchDetails.getEndDate());
        existingBatch.setTrainerName(batchDetails.getTrainerName());

        if (batchDetails.getCourse() != null) {
            Long courseId = batchDetails.getCourse().getId();

            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() ->
                            new RuntimeException("Course not found with id: " + courseId));

            existingBatch.setCourse(course);
        }

        return batchRepository.save(existingBatch);
    }

    @Override
    @Audit(action = "DELETE", entityType = "Batch")
    public void deleteBatch(Long id) {
        Batch batch = getBatchById(id);
        batchRepository.delete(batch);
    }
}