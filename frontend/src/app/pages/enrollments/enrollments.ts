import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { timeout } from 'rxjs';
import {
  Enrollment,
  EnrollmentRequest,
  EnrollmentService,
} from '../../services/enrollment.service';
import { BatchService, Batch } from '../../services/batch.service';
import { StudentService, Student } from '../../services/student.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-enrollments',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './enrollments.html',
  styleUrl: './enrollments.css',
})
export class Enrollments implements OnInit {
  private readonly enrollmentService = inject(EnrollmentService);
  private readonly batchService = inject(BatchService);
  private readonly studentService = inject(StudentService);
  private readonly authService = inject(AuthService);

  enrollments: Enrollment[] = [];
  batches: Batch[] = [];
  students: Student[] = [];
  userRole = '';
  userStudentId = '';

  isLoading = true;
  isSubmitting = false;
  errorMessage = '';
  message = '';

  showModal = false;
  isEditMode = false;
  editingId: number | null = null;

  form = {
    studentId: '',
    batchId: '',
    enrollmentDate: new Date().toISOString().slice(0, 10),
    status: 'ACTIVE',
  };

  filters = {
    studentId: '',
    batchId: '',
    status: '',
  };

  ngOnInit(): void {
    this.userRole = localStorage.getItem('placement_user_role') || '';
    this.userStudentId = localStorage.getItem('placement_student_id') || '';

    this.loadBatches();

    if (this.userRole === 'ADMIN') {
      this.loadStudents();
      this.loadAllEnrollments();
    } else if (this.userRole === 'STUDENT') {
      this.loadStudentEnrollments();
    } else {
      this.loadAllEnrollments();
    }
  }

  loadAllEnrollments(): void {
    this.isLoading = true;
    this.enrollmentService
      .getAll()
      .pipe(timeout(10000))
      .subscribe({
        next: (enrollments) => {
          this.enrollments = enrollments;
          this.isLoading = false;
        },
        error: () => {
          this.errorMessage = 'Unable to load enrollments.';
          this.isLoading = false;
        },
      });
  }

  loadStudentEnrollments(): void {
    this.isLoading = true;
    if (!this.userStudentId) {
      this.errorMessage =
        'Student profile not found. Please log in again.';
      this.isLoading = false;
      return;
    }

    this.enrollmentService
      .getByStudent(Number(this.userStudentId))
      .pipe(timeout(10000))
      .subscribe({
        next: (enrollments) => {
          this.enrollments = enrollments;
          this.isLoading = false;
        },
        error: () => {
          this.errorMessage = 'Unable to load your enrollments.';
          this.isLoading = false;
        },
      });
  }

  loadBatches(): void {
    this.batchService
      .getAll()
      .pipe(timeout(10000))
      .subscribe({
        next: (batches) => {
          this.batches = batches;
        },
        error: () => {
          this.errorMessage = 'Unable to load batches.';
        },
      });
  }

  loadStudents(): void {
    this.studentService
      .getAll()
      .pipe(timeout(10000))
      .subscribe({
        next: (students) => {
          this.students = students;
        },
        error: () => {
          this.errorMessage = 'Unable to load students.';
        },
      });
  }

  openModal(enrollment?: Enrollment): void {
    this.errorMessage = '';
    this.message = '';

    if (enrollment) {
      this.isEditMode = true;
      this.editingId = enrollment.id;
      this.form = {
        studentId: enrollment.student?.id.toString() || '',
        batchId: enrollment.batch?.id.toString() || '',
        enrollmentDate: enrollment.enrollmentDate,
        status: enrollment.status,
      };
    } else {
      this.isEditMode = false;
      this.editingId = null;
      this.form = {
        studentId: '',
        batchId: '',
        enrollmentDate: new Date().toISOString().slice(0, 10),
        status: 'ACTIVE',
      };
    }

    this.showModal = true;
  }

  closeModal(): void {
    this.showModal = false;
    this.isEditMode = false;
    this.editingId = null;
  }

  submitForm(): void {
    if (!this.form.studentId || !this.form.batchId) {
      this.errorMessage = 'Please fill in all required fields.';
      return;
    }

    this.isSubmitting = true;
    this.errorMessage = '';
    this.message = '';

    const request: EnrollmentRequest = {
      studentId: Number(this.form.studentId),
      batchId: Number(this.form.batchId),
      enrollmentDate: this.form.enrollmentDate,
      status: this.form.status,
    };

    if (this.isEditMode && this.editingId) {
      this.enrollmentService
        .update(this.editingId, request)
        .pipe(timeout(10000))
        .subscribe({
          next: () => {
            this.isSubmitting = false;
            this.message = 'Enrollment updated successfully.';
            this.closeModal();
            this.loadAllEnrollments();
          },
          error: () => {
            this.isSubmitting = false;
            this.errorMessage =
              'Unable to update enrollment. It may already exist.';
          },
        });
    } else {
      this.enrollmentService
        .create(request)
        .pipe(timeout(10000))
        .subscribe({
          next: () => {
            this.isSubmitting = false;
            this.message = 'Enrollment created successfully.';
            this.closeModal();
            this.loadAllEnrollments();
          },
          error: () => {
            this.isSubmitting = false;
            this.errorMessage =
              'Unable to create enrollment. It may already exist.';
          },
        });
    }
  }

  deleteEnrollment(id: number): void {
    if (
      !confirm(
        'Are you sure you want to delete this enrollment?'
      )
    ) {
      return;
    }

    this.enrollmentService
      .delete(id)
      .pipe(timeout(10000))
      .subscribe({
        next: () => {
          this.message = 'Enrollment deleted successfully.';
          this.loadAllEnrollments();
        },
        error: () => {
          this.errorMessage = 'Unable to delete enrollment.';
        },
      });
  }

  applyFilters(): void {
    if (!this.filters.studentId && !this.filters.batchId && !this.filters.status) {
      this.loadAllEnrollments();
      return;
    }

    const filtered = this.enrollments.filter((e) => {
      const matchStudent = !this.filters.studentId || e.student?.id.toString() === this.filters.studentId;
      const matchBatch = !this.filters.batchId || e.batch?.id.toString() === this.filters.batchId;
      const matchStatus = !this.filters.status || e.status === this.filters.status;
      return matchStudent && matchBatch && matchStatus;
    });

    this.enrollments = filtered;
  }

  resetFilters(): void {
    this.filters = {
      studentId: '',
      batchId: '',
      status: '',
    };
    this.loadAllEnrollments();
  }

  getBatchName(batchId: number): string {
    return (
      this.batches.find((b) => b.id === batchId)?.batchName ||
      'Unknown'
    );
  }

  getStudentName(studentId: number): string {
    return (
      this.students.find((s) => s.id === studentId)?.name ||
      'Unknown'
    );
  }

  canEdit(): boolean {
    return this.userRole === 'ADMIN';
  }

  canDelete(): boolean {
    return this.userRole === 'ADMIN';
  }
}
