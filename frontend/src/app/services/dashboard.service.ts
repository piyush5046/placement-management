import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface DashboardStats {
  totalUsers: number;
  totalCourses: number;
  totalBatches: number;
  totalJobs: number;
  totalApplications: number;
  totalEnrollments: number;
}

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api';

  getAdminStats(): Observable<DashboardStats> {
    return this.http.get<DashboardStats>(`${this.apiUrl}/admin/stats`);
  }

  getUsersCount(): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/users/count`);
  }

  getCoursesCount(): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/courses/count`);
  }

  getBatchesCount(): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/batches/count`);
  }

  getJobsCount(): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/jobs/count`);
  }

  getApplicationsCount(): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/applications/count`);
  }

  getEnrollmentsCount(): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/enrollments/count`);
  }
}
