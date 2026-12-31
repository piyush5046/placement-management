package com.example.placement.service;

import java.time.LocalDate;
import java.util.List;

import com.example.placement.entity.Attendance;

public interface AttendanceService {

    Attendance createAttendance(
            Attendance attendance,
            Long enrollmentId);

    List<Attendance> getAllAttendance();

    Attendance getAttendanceById(Long id);

    List<Attendance> getByEnrollment(Long enrollmentId);

    List<Attendance> getByDate(LocalDate date);

    Attendance updateAttendance(
            Long id,
            Attendance attendance,
            Long enrollmentId);

    void deleteAttendance(Long id);
}
