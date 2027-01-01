import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { timeout } from 'rxjs';
import { Job, JobRequest, JobService } from '../../services/job.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-jobs-management',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './jobs-management.html',
  styleUrl: './jobs-management.css',
})
export class JobsManagement implements OnInit {
  private readonly jobService = inject(JobService);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  jobs: Job[] = [];
  userRole = '';

  isLoading = true;
  isSubmitting = false;
  errorMessage = '';
  message = '';

  showModal = false;
  isEditMode = false;
  editingId: number | null = null;

  form: JobRequest = {
    jobTitle: '',
    companyName: '',
    description: '',
    location: '',
    salary: 0,
    requiredSkills: '',
    applicationDeadline: '',
  };

  filters = {
    companyName: '',
    location: '',
    searchTerm: '',
  };

  ngOnInit(): void {
    this.userRole = localStorage.getItem('placement_user_role') || '';

    if (this.userRole !== 'ADMIN') {
      this.router.navigate(['/dashboard']);
      return;
    }

    this.loadJobs();
  }

  loadJobs(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.jobService
      .getJobs()
      .pipe(timeout(10000))
      .subscribe({
        next: (jobs) => {
          this.jobs = this.applyFilters(jobs);
          this.isLoading = false;
        },
        error: () => {
          this.errorMessage = 'Unable to load jobs.';
          this.isLoading = false;
        },
      });
  }

  applyFilters(data: Job[]): Job[] {
    return data.filter((job) => {
      const companyMatch =
        !this.filters.companyName ||
        job.companyName.toLowerCase().includes(this.filters.companyName.toLowerCase());
      const locationMatch =
        !this.filters.location ||
        job.location.toLowerCase().includes(this.filters.location.toLowerCase());
      const searchMatch =
        !this.filters.searchTerm ||
        job.jobTitle.toLowerCase().includes(this.filters.searchTerm.toLowerCase()) ||
        job.description.toLowerCase().includes(this.filters.searchTerm.toLowerCase());
      return companyMatch && locationMatch && searchMatch;
    });
  }

  onFilterChange(): void {
    this.loadJobs();
  }

  openModal(job?: Job): void {
    this.isEditMode = !!job;
    this.editingId = job?.id ?? null;

    if (job) {
      this.form = {
        jobTitle: job.jobTitle,
        companyName: job.companyName,
        description: job.description,
        location: job.location,
        salary: job.salary,
        requiredSkills: job.requiredSkills,
        applicationDeadline: job.applicationDeadline,
      };
    } else {
      this.form = {
        jobTitle: '',
        companyName: '',
        description: '',
        location: '',
        salary: 0,
        requiredSkills: '',
        applicationDeadline: '',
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
      jobTitle: '',
      companyName: '',
      description: '',
      location: '',
      salary: 0,
      requiredSkills: '',
      applicationDeadline: '',
    };
  }

  submitForm(): void {
    if (
      !this.form.jobTitle ||
      !this.form.companyName ||
      !this.form.description ||
      !this.form.location ||
      !this.form.salary ||
      !this.form.requiredSkills ||
      !this.form.applicationDeadline
    ) {
      this.errorMessage = 'All fields are required.';
      return;
    }

    if (this.form.salary <= 0) {
      this.errorMessage = 'Salary must be greater than 0.';
      return;
    }

    if (new Date(this.form.applicationDeadline) <= new Date()) {
      this.errorMessage = 'Application deadline must be in the future.';
      return;
    }

    this.isSubmitting = true;
    this.errorMessage = '';
    this.message = '';

    const request = {
      ...this.form,
      salary: Number(this.form.salary),
    };

    if (this.isEditMode && this.editingId) {
      this.jobService
        .update(this.editingId, request)
        .pipe(timeout(10000))
        .subscribe({
          next: () => {
            this.message = 'Job updated successfully!';
            this.isSubmitting = false;
            setTimeout(() => {
              this.closeModal();
              this.loadJobs();
            }, 1500);
          },
          error: () => {
            this.errorMessage = 'Failed to update job. Please try again.';
            this.isSubmitting = false;
          },
        });
    } else {
      this.jobService
        .create(request)
        .pipe(timeout(10000))
        .subscribe({
          next: () => {
            this.message = 'Job posted successfully!';
            this.isSubmitting = false;
            setTimeout(() => {
              this.closeModal();
              this.loadJobs();
            }, 1500);
          },
          error: () => {
            this.errorMessage = 'Failed to post job. Please try again.';
            this.isSubmitting = false;
          },
        });
    }
  }

  deleteJob(id: number): void {
    if (!confirm('Are you sure you want to delete this job posting?')) {
      return;
    }

    this.jobService
      .delete(id)
      .pipe(timeout(10000))
      .subscribe({
        next: () => {
          this.message = 'Job deleted successfully!';
          this.loadJobs();
        },
        error: () => {
          this.errorMessage = 'Failed to delete job. Please try again.';
        },
      });
  }

  formatSalary(salary: number): string {
    return salary.toLocaleString('en-IN', {
      style: 'currency',
      currency: 'INR',
      minimumFractionDigits: 0,
    });
  }
}
