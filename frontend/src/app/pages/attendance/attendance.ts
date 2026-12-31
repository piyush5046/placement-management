import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { timeout } from 'rxjs';
import { Attendance, AttendanceService } from '../../services/attendance.service';
import { Enrollment, EnrollmentService } from '../../services/enrollment.service';

@Component({
  selector: 'app-attendance',
  imports: [FormsModule, RouterLink],
  templateUrl: './attendance.html',
  styleUrl: './attendance.css',
})
export class AttendancePage implements OnInit {
  private readonly enrollmentService = inject(EnrollmentService);
  private readonly attendanceService = inject(AttendanceService);

  enrollments: Enrollment[] = [];
  attendance: Attendance[] = [];
  selectedEnrollmentId = '';
  isLoading = true;
  errorMessage = '';
  private loadingFallbackTimer?: ReturnType<typeof setTimeout>;

  private startLoadingFallback(): void {
    clearTimeout(this.loadingFallbackTimer);
    this.loadingFallbackTimer = setTimeout(() => {
      if (this.isLoading) {
        this.errorMessage = 'Attendance request timed out. Check that Spring Boot is running on port 8080.';
        this.isLoading = false;
      }
    }, 15000);
  }

  ngOnInit(): void {
    const studentId = Number(localStorage.getItem('placement_student_id'));
    if (!studentId) {
      this.errorMessage = 'Student profile not found. Please log in again.';
      this.isLoading = false;
      return;
    }

    this.startLoadingFallback();

    this.enrollmentService.getByStudent(studentId).pipe(timeout(10000)).subscribe({
      next: enrollments => {
        clearTimeout(this.loadingFallbackTimer);
        this.enrollments = enrollments;
        if (enrollments.length) {
          this.selectedEnrollmentId = String(enrollments[0].id);
          this.loadAttendance();
        } else {
          this.isLoading = false;
        }
      },
      error: () => {
        clearTimeout(this.loadingFallbackTimer);
        this.errorMessage = 'Unable to load enrollments. Check that the backend is running on port 8080.';
        this.isLoading = false;
      },
    });
  }

  loadAttendance(): void {
    this.isLoading = true;
    this.startLoadingFallback();
    this.attendanceService.getByEnrollment(Number(this.selectedEnrollmentId)).pipe(timeout(10000)).subscribe({
      next: attendance => {
        clearTimeout(this.loadingFallbackTimer);
        this.attendance = attendance;
        this.isLoading = false;
      },
      error: () => {
        clearTimeout(this.loadingFallbackTimer);
        this.errorMessage = 'Unable to load attendance. Check that the backend is running on port 8080.';
        this.isLoading = false;
      },
    });
  }
}
