package com.example.placement.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.placement.entity.Attendance;
import com.example.placement.entity.Enrollment;
import com.example.placement.repository.AttendanceRepository;
import com.example.placement.repository.EnrollmentRepository;
import com.example.placement.security.Audit;
import com.example.placement.service.AttendanceService;

@Service
public class AttendanceServiceImpl
        implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EnrollmentRepository enrollmentRepository;

    public AttendanceServiceImpl(
            AttendanceRepository attendanceRepository,
            EnrollmentRepository enrollmentRepository) {

        this.attendanceRepository = attendanceRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Override
    @Audit(action = "CREATE", entityType = "Attendance")
    public Attendance createAttendance(
            Attendance attendance,
            Long enrollmentId) {
        Enrollment enrollment =
                enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() ->
                        new RuntimeException(
                            "Enrollment not found with id: "
                            + enrollmentId));

        attendance.setEnrollment(enrollment);

        return attendanceRepository.save(attendance);
    }

    @Override
    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAll();
    }

    @Override
    public Attendance getAttendanceById(Long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                            "Attendance not found with id: " + id));
    }

    @Override
    public List<Attendance> getByEnrollment(
            Long enrollmentId) {

        return attendanceRepository
                .findByEnrollmentId(enrollmentId);
    }

    @Override
    public List<Attendance> getByDate(LocalDate date) {
        return attendanceRepository
                .findByAttendanceDate(date);
    }

    @Override
    @Audit(action = "UPDATE", entityType = "Attendance")
    public Attendance updateAttendance(
            Long id,
            Attendance attendanceDetails,
            Long enrollmentId) {

        Attendance existingAttendance =
                getAttendanceById(id);

        existingAttendance.setAttendanceDate(
                attendanceDetails.getAttendanceDate());

        existingAttendance.setStatus(
                attendanceDetails.getStatus());

        existingAttendance.setRemarks(
                attendanceDetails.getRemarks());

        if (enrollmentId != null) {
            Enrollment enrollment =
                    enrollmentRepository.findById(enrollmentId)
                    .orElseThrow(() ->
                            new RuntimeException(
                                "Enrollment not found with id: "
                                + enrollmentId));

            existingAttendance.setEnrollment(enrollment);
        }

        return attendanceRepository.save(existingAttendance);
    }

    @Override
    @Audit(action = "DELETE", entityType = "Attendance")
    public void deleteAttendance(Long id) {
        Attendance attendance = getAttendanceById(id);
        attendanceRepository.delete(attendance);
    }
}
