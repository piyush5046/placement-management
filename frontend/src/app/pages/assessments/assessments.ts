import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { timeout } from 'rxjs';
import { Assessment, AssessmentService } from '../../services/assessment.service';
import { Enrollment, EnrollmentService } from '../../services/enrollment.service';

@Component({
  selector: 'app-assessments',
  imports: [FormsModule, RouterLink],
  templateUrl: './assessments.html',
  styleUrl: './assessments.css',
})
export class Assessments implements OnInit {
  private readonly enrollmentService = inject(EnrollmentService);
  private readonly assessmentService = inject(AssessmentService);

  enrollments: Enrollment[] = [];
  assessments: Assessment[] = [];
  selectedEnrollmentId = '';
  isLoading = true;
  errorMessage = '';

  ngOnInit(): void {
    const studentId = Number(localStorage.getItem('placement_student_id'));
    if (!studentId) {
      this.errorMessage = 'Student profile not found. Please log in again.';
      this.isLoading = false;
      return;
    }

    this.enrollmentService.getByStudent(studentId).pipe(timeout(10000)).subscribe({
      next: enrollments => {
        this.enrollments = enrollments;
        if (enrollments.length) {
          this.selectedEnrollmentId = String(enrollments[0].id);
          this.loadAssessments();
        } else {
          this.isLoading = false;
        }
      },
      error: () => {
        this.errorMessage = 'Unable to load enrollments.';
        this.isLoading = false;
      },
    });
  }

  loadAssessments(): void {
    this.isLoading = true;
    this.assessmentService.getByEnrollment(Number(this.selectedEnrollmentId)).pipe(timeout(10000)).subscribe({
      next: assessments => { this.assessments = assessments; this.isLoading = false; },
      error: () => { this.errorMessage = 'Unable to load assessments.'; this.isLoading = false; },
    });
  }
}
