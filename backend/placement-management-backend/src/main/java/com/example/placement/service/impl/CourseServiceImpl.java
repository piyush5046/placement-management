package com.example.placement.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.placement.entity.Course;
import com.example.placement.repository.CourseRepository;
import com.example.placement.security.Audit;
import com.example.placement.service.CourseService;

@Service
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;

    public CourseServiceImpl(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    @Audit(action = "CREATE", entityType = "Course")
    public Course createCourse(Course course) {
        return courseRepository.save(course);
    }

    @Override
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    @Override
    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Course not found with id: " + id));
    }

    @Override
    @Audit(action = "UPDATE", entityType = "Course")
    public Course updateCourse(Long id, Course courseDetails) {
        Course existingCourse = getCourseById(id);

        existingCourse.setCourseName(courseDetails.getCourseName());
        existingCourse.setDescription(courseDetails.getDescription());
        existingCourse.setDuration(courseDetails.getDuration());
        existingCourse.setTechnology(courseDetails.getTechnology());

        return courseRepository.save(existingCourse);
    }

    @Override
    @Audit(action = "DELETE", entityType = "Course")
    public void deleteCourse(Long id) {
        Course course = getCourseById(id);
        courseRepository.delete(course);
    }
}