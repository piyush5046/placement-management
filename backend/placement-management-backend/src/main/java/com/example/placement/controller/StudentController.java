package com.example.placement.controller;

import com.example.placement.dto.StudentRequest;
import com.example.placement.entity.Student;
import com.example.placement.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "http://localhost:4200")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(
            @Valid @RequestBody StudentRequest request) {

        Student student = new Student();

        student.setName(request.getName());
        student.setEmail(request.getEmail());
        student.setPhone(request.getPhone());
        student.setQualification(request.getQualification());
        student.setAddress(request.getAddress());

        Student savedStudent = studentService.createStudent(student);

        return ResponseEntity.ok(savedStudent);
    }
}