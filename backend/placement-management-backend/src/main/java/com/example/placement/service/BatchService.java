package com.example.placement.service;

import java.util.List;

import com.example.placement.entity.Batch;

public interface BatchService {

    Batch createBatch(Batch batch);

    List<Batch> getAllBatches();

    Batch getBatchById(Long id);

    List<Batch> getBatchesByCourse(Long courseId);

    Batch updateBatch(Long id, Batch batch);

    void deleteBatch(Long id);
}