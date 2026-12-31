package com.example.placement.controller;

import java.util.List;
import com.example.placement.dto.BatchRequest;
import com.example.placement.entity.Batch;
import com.example.placement.repository.CourseRepository;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.placement.service.BatchService;
import com.example.placement.entity.Course;

@RestController
@RequestMapping("/api/batches")
@CrossOrigin(origins = "http://localhost:4200")
public class BatchController {

	private final BatchService batchService;
	private final CourseRepository courseRepository;

	public BatchController(
	        BatchService batchService,
	        CourseRepository courseRepository) {
	    this.batchService = batchService;
	    this.courseRepository = courseRepository;
	}

	@PostMapping
	public ResponseEntity<Batch> createBatch(
	        @Valid @RequestBody BatchRequest request) {

	    Course course = courseRepository.findById(request.getCourseId())
	            .orElseThrow(() ->
	                    new RuntimeException("Course not found"));

	    Batch batch = new Batch();
	    batch.setBatchName(request.getBatchName());
	    batch.setStartDate(request.getStartDate());
	    batch.setEndDate(request.getEndDate());
	    batch.setTrainerName(request.getTrainerName());
	    batch.setCourse(course);

	    return ResponseEntity.ok(batchService.createBatch(batch));
	}

    @GetMapping
    public ResponseEntity<List<Batch>> getAllBatches() {
        return ResponseEntity.ok(batchService.getAllBatches());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Batch> getBatchById(
            @PathVariable Long id) {

        return ResponseEntity.ok(batchService.getBatchById(id));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Batch>> getBatchesByCourse(
            @PathVariable Long courseId) {

        return ResponseEntity.ok(
                batchService.getBatchesByCourse(courseId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Batch> updateBatch(
            @PathVariable Long id,
            @RequestBody Batch batch) {

        return ResponseEntity.ok(
                batchService.updateBatch(id, batch));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBatch(
            @PathVariable Long id) {

        batchService.deleteBatch(id);

        return ResponseEntity.ok("Batch deleted successfully");
    }
}
