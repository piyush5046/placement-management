import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { timeout } from 'rxjs';
import { Batch, BatchRequest, BatchService } from '../../services/batch.service';
import { Course, CourseService } from '../../services/course.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-batches',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './batches.html',
  styleUrl: './batches.css',
})
export class Batches implements OnInit {
  private readonly batchService = inject(BatchService);
  private readonly courseService = inject(CourseService);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  batches: Batch[] = [];
  courses: Course[] = [];
  userRole = '';

  isLoading = true;
  isSubmitting = false;
  errorMessage = '';
  message = '';

  showModal = false;
  isEditMode = false;
  editingId: number | null = null;

  form: BatchRequest = {
    batchName: '',
    startDate: '',
    endDate: '',
    trainerName: '',
    courseId: 0,
  };

  filters = {
    courseId: 0,
    trainerName: '',
  };

  ngOnInit(): void {
    this.userRole = localStorage.getItem('placement_user_role') || '';

    // Only Admin and Trainer can manage batches
    if (this.userRole !== 'ADMIN' && this.userRole !== 'TRAINER') {
      this.router.navigate(['/dashboard']);
      return;
    }

    this.loadCourses();
    this.loadBatches();
  }

  loadBatches(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.batchService
      .getAll()
      .pipe(timeout(10000))
      .subscribe({
        next: (batches) => {
          this.batches = this.applyFilters(batches);
          this.isLoading = false;
        },
        error: () => {
          this.errorMessage = 'Unable to load batches.';
          this.isLoading = false;
        },
      });
  }

  loadCourses(): void {
    this.courseService
      .getCourses()
      .pipe(timeout(10000))
      .subscribe({
        next: (courses) => {
          this.courses = courses;
        },
        error: () => {
          this.errorMessage = 'Unable to load courses.';
        },
      });
  }

  applyFilters(data: Batch[]): Batch[] {
    return data.filter((batch) => {
      const courseMatch =
        this.filters.courseId === 0 || batch.course?.id === this.filters.courseId;
      const trainerMatch =
        !this.filters.trainerName ||
        batch.trainerName.toLowerCase().includes(this.filters.trainerName.toLowerCase());
      return courseMatch && trainerMatch;
    });
  }

  onFilterChange(): void {
    this.loadBatches();
  }

  openModal(batch?: Batch): void {
    this.isEditMode = !!batch;
    this.editingId = batch?.id ?? null;

    if (batch) {
      this.form = {
        batchName: batch.batchName,
        startDate: batch.startDate,
        endDate: batch.endDate,
        trainerName: batch.trainerName,
        courseId: batch.course?.id ?? 0,
      };
    } else {
      this.form = {
        batchName: '',
        startDate: '',
        endDate: '',
        trainerName: '',
        courseId: 0,
      };
    }

    this.message = '';
    this.errorMessage = '';
    this.showModal = true;
  }

  closeModal(): void {
    this.showModal = false;
    this.isEditMode = false;
    this.editingId = null;
    this.form = {
      batchName: '',
      startDate: '',
      endDate: '',
      trainerName: '',
      courseId: 0,
    };
  }

  submitForm(): void {
    if (
      !this.form.batchName ||
      !this.form.startDate ||
      !this.form.endDate ||
      !this.form.trainerName ||
      !this.form.courseId
    ) {
      this.errorMessage = 'All fields are required.';
      return;
    }

    if (new Date(this.form.endDate) <= new Date(this.form.startDate)) {
      this.errorMessage = 'End date must be after start date.';
      return;
    }

    this.isSubmitting = true;
    this.errorMessage = '';
    this.message = '';

    const request = {
      ...this.form,
      courseId: Number(this.form.courseId),
    };

    if (this.isEditMode && this.editingId) {
      this.batchService
        .update(this.editingId, request)
        .pipe(timeout(10000))
        .subscribe({
          next: () => {
            this.message = 'Batch updated successfully!';
            this.isSubmitting = false;
            setTimeout(() => {
              this.closeModal();
              this.loadBatches();
            }, 1500);
          },
          error: () => {
            this.errorMessage = 'Failed to update batch. Please try again.';
            this.isSubmitting = false;
          },
        });
    } else {
      this.batchService
        .create(request)
        .pipe(timeout(10000))
        .subscribe({
          next: () => {
            this.message = 'Batch created successfully!';
            this.isSubmitting = false;
            setTimeout(() => {
              this.closeModal();
              this.loadBatches();
            }, 1500);
          },
          error: () => {
            this.errorMessage = 'Failed to create batch. Please try again.';
            this.isSubmitting = false;
          },
        });
    }
  }

  deleteBatch(id: number): void {
    if (!confirm('Are you sure you want to delete this batch?')) {
      return;
    }

    this.batchService
      .delete(id)
      .pipe(timeout(10000))
      .subscribe({
        next: () => {
          this.message = 'Batch deleted successfully!';
          this.loadBatches();
        },
        error: () => {
          this.errorMessage = 'Failed to delete batch. Please try again.';
        },
      });
  }

  getCourseName(courseId?: number): string {
    if (!courseId) return 'Unknown Course';
    return this.courses.find(c => c.id === courseId)?.courseName || 'Unknown Course';
  }

  canEdit(batch: Batch): boolean {
    // Admin can edit all batches, Trainer can edit batches
    return this.userRole === 'ADMIN' || this.userRole === 'TRAINER';
  }

  canDelete(batch: Batch): boolean {
    // Only Admin can delete batches
    return this.userRole === 'ADMIN';
  }
}
