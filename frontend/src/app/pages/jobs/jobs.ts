import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { timeout } from 'rxjs';
import { ApplicationService } from '../../services/application.service';
import { Job, JobService } from '../../services/job.service';

@Component({
  selector: 'app-jobs',
  imports: [FormsModule, RouterLink],
  templateUrl: './jobs.html',
  styleUrl: './jobs.css',
})
export class Jobs implements OnInit {
  private readonly jobService = inject(JobService);
  private readonly applicationService = inject(ApplicationService);

  jobs: Job[] = [];
  selectedJob: Job | null = null;
  studentId = '';
  resumeUrl = '';
  coverLetter = '';
  message = '';
  errorMessage = '';
  isLoading = true;
  isSubmitting = false;

  ngOnInit(): void {
    this.studentId = localStorage.getItem('placement_student_id') ?? '';
    this.jobService.getJobs().pipe(timeout(10000)).subscribe({
      next: jobs => {
        this.jobs = jobs;
        this.isLoading = false;
      },
      error: () => {
        this.errorMessage = 'Unable to load jobs.';
        this.isLoading = false;
      },
    });
  }

  openApplication(job: Job): void {
    this.selectedJob = job;
    this.message = '';
    this.errorMessage = '';
  }

  submitApplication(): void {
    if (!this.selectedJob) return;

    if (!this.studentId) {
      this.errorMessage = 'Your student profile is not linked. Please log in again.';
      return;
    }

    this.isSubmitting = true;
    this.message = '';
    this.errorMessage = '';

    this.applicationService.apply({
      studentId: Number(this.studentId),
      jobId: this.selectedJob.id,
      applicationDate: new Date().toISOString().slice(0, 10),
      status: 'APPLIED',
      resumeUrl: this.resumeUrl,
      coverLetter: this.coverLetter,
    }).subscribe({
      next: () => {
        this.isSubmitting = false;
        this.message = 'Application submitted successfully.';
        this.selectedJob = null;
      },
      error: () => {
        this.isSubmitting = false;
        this.errorMessage = 'Unable to submit the application.';
      },
    });
  }
}
