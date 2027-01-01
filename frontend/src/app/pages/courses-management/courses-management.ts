import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { timeout } from 'rxjs';
import { Course, CourseRequest, CourseService } from '../../services/course.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-courses-management',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './courses-management.html',
  styleUrl: './courses-management.css',
})
export class CoursesManagement implements OnInit {
  private readonly courseService = inject(CourseService);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  courses: Course[] = [];
  userRole = '';

  isLoading = true;
  isSubmitting = false;
  errorMessage = '';
  message = '';

  showModal = false;
  isEditMode = false;
  editingId: number | null = null;

  form: CourseRequest = {
    courseName: '',
    description: '',
    duration: '',
    technology: '',
  };

  filters = {
    technology: '',
    searchTerm: '',
  };

  ngOnInit(): void {
    this.userRole = localStorage.getItem('placement_user_role') || '';

    if (this.userRole !== 'ADMIN') {
      this.router.navigate(['/dashboard']);
      return;
    }

    this.loadCourses();
  }

  loadCourses(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.courseService
      .getCourses()
      .pipe(timeout(10000))
      .subscribe({
        next: (courses) => {
          this.courses = this.applyFilters(courses);
          this.isLoading = false;
        },
        error: () => {
          this.errorMessage = 'Unable to load courses.';
          this.isLoading = false;
        },
      });
  }

  applyFilters(data: Course[]): Course[] {
    return data.filter((course) => {
      const technologyMatch =
        !this.filters.technology ||
        course.technology.toLowerCase().includes(this.filters.technology.toLowerCase());
      const searchMatch =
        !this.filters.searchTerm ||
        course.courseName.toLowerCase().includes(this.filters.searchTerm.toLowerCase()) ||
        course.description.toLowerCase().includes(this.filters.searchTerm.toLowerCase());
      return technologyMatch && searchMatch;
    });
  }

  onFilterChange(): void {
    this.loadCourses();
  }

  openModal(course?: Course): void {
    this.isEditMode = !!course;
    this.editingId = course?.id ?? null;

    if (course) {
      this.form = {
        courseName: course.courseName,
        description: course.description,
        duration: course.duration,
        technology: course.technology,
      };
    } else {
      this.form = {
        courseName: '',
        description: '',
        duration: '',
        technology: '',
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
      courseName: '',
      description: '',
      duration: '',
      technology: '',
    };
  }

  submitForm(): void {
    if (
      !this.form.courseName ||
      !this.form.description ||
      !this.form.duration ||
      !this.form.technology
    ) {
      this.errorMessage = 'All fields are required.';
      return;
    }

    this.isSubmitting = true;
    this.errorMessage = '';
    this.message = '';

    if (this.isEditMode && this.editingId) {
      this.courseService
        .update(this.editingId, this.form)
        .pipe(timeout(10000))
        .subscribe({
          next: () => {
            this.message = 'Course updated successfully!';
            this.isSubmitting = false;
            setTimeout(() => {
              this.closeModal();
              this.loadCourses();
            }, 1500);
          },
          error: () => {
            this.errorMessage = 'Failed to update course. Please try again.';
            this.isSubmitting = false;
          },
        });
    } else {
      this.courseService
        .create(this.form)
        .pipe(timeout(10000))
        .subscribe({
          next: () => {
            this.message = 'Course created successfully!';
            this.isSubmitting = false;
            setTimeout(() => {
              this.closeModal();
              this.loadCourses();
            }, 1500);
          },
          error: () => {
            this.errorMessage = 'Failed to create course. Please try again.';
            this.isSubmitting = false;
          },
        });
    }
  }

  deleteCourse(id: number): void {
    if (!confirm('Are you sure you want to delete this course?')) {
      return;
    }

    this.courseService
      .delete(id)
      .pipe(timeout(10000))
      .subscribe({
        next: () => {
          this.message = 'Course deleted successfully!';
          this.loadCourses();
        },
        error: () => {
          this.errorMessage = 'Failed to delete course. Please try again.';
        },
      });
  }
}
