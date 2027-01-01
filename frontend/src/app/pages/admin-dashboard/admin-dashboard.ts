import { Component, OnInit, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { timeout } from 'rxjs';
import { AuthService } from '../../services/auth.service';
import { DashboardService } from '../../services/dashboard.service';
import { CourseService } from '../../services/course.service';
import { BatchService } from '../../services/batch.service';
import { JobService } from '../../services/job.service';
import { EnrollmentService } from '../../services/enrollment.service';

@Component({
  selector: 'app-admin-dashboard',
  imports: [CommonModule, RouterLink],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.css',
})
export class AdminDashboard implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly dashboardService = inject(DashboardService);
  private readonly courseService = inject(CourseService);
  private readonly batchService = inject(BatchService);
  private readonly jobService = inject(JobService);
  private readonly enrollmentService = inject(EnrollmentService);
  private readonly router = inject(Router);

  isLoading = true;
  errorMessage = '';

  stats = {
    totalUsers: 0,
    totalCourses: 0,
    totalBatches: 0,
    totalJobs: 0,
    totalApplications: 0,
    totalEnrollments: 0,
  };

  userRole = '';

  ngOnInit(): void {
    this.userRole = this.authService.getUserRole() || '';

    // Only admins can access this dashboard
    if (!this.authService.isAdmin()) {
      this.router.navigate(['/dashboard']);
      return;
    }

    this.loadStats();
  }

  loadStats(): void {
    this.isLoading = true;
    this.errorMessage = '';

    // Try to load combined stats endpoint first, fall back to individual calls
    this.dashboardService
      .getAdminStats()
      .pipe(timeout(10000))
      .subscribe({
        next: (stats) => {
          this.stats = stats;
          this.isLoading = false;
        },
        error: () => {
          // Fallback: load individual stats
          this.loadIndividualStats();
        },
      });
  }

  private loadIndividualStats(): void {
    const coursesSub = this.courseService.getCourses().pipe(timeout(10000));
    const batchesSub = this.batchService.getAll().pipe(timeout(10000));
    const jobsSub = this.jobService.getJobs().pipe(timeout(10000));
    const enrollmentsSub = this.enrollmentService
      .getAll()
      .pipe(timeout(10000));

    coursesSub.subscribe({
      next: (courses) => {
        this.stats.totalCourses = courses.length;
      },
      error: () => {
        this.stats.totalCourses = 0;
      },
    });

    batchesSub.subscribe({
      next: (batches: any[]) => {
        this.stats.totalBatches = batches.length;
      },
      error: () => {
        this.stats.totalBatches = 0;
      },
    });

    jobsSub.subscribe({
      next: (jobs) => {
        this.stats.totalJobs = jobs.length;
      },
      error: () => {
        this.stats.totalJobs = 0;
      },
    });

    enrollmentsSub.subscribe({
      next: (enrollments) => {
        this.stats.totalEnrollments = enrollments.length;
        this.isLoading = false;
      },
      error: () => {
        this.stats.totalEnrollments = 0;
        this.isLoading = false;
      },
    });
  }

  logout(): void {
    this.authService.logout();
  }
}
