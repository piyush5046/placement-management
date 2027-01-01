import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface JobApplicationRequest {
  studentId: number;
  jobId: number;
  applicationDate: string;
  status: string;
  resumeUrl: string;
  coverLetter: string;
}

export interface JobApplication {
  id: number;
  applicationDate: string;
  status: string;
  resumeUrl: string;
  coverLetter: string;
  student?: {
    id: number;
    firstName: string;
    lastName: string;
    email: string;
  };
  job?: {
    id: number;
    jobTitle: string;
    companyName: string;
    location: string;
  };
}

export interface StatusUpdate {
  status: 'APPLIED' | 'UNDER_REVIEW' | 'SHORTLISTED' | 'REJECTED' | 'SELECTED';
  comments?: string;
}

@Injectable({ providedIn: 'root' })
export class ApplicationService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/applications';

  apply(request: JobApplicationRequest): Observable<unknown> {
    return this.http.post(this.apiUrl, request);
  }

  getByStudent(studentId: number): Observable<JobApplication[]> {
    return this.http.get<JobApplication[]>(`${this.apiUrl}/student/${studentId}`);
  }

  getAllApplications(): Observable<JobApplication[]> {
    return this.http.get<JobApplication[]>(this.apiUrl);
  }

  getApplicationById(id: number): Observable<JobApplication> {
    return this.http.get<JobApplication>(`${this.apiUrl}/${id}`);
  }

  getByStatus(status: string): Observable<JobApplication[]> {
    return this.http.get<JobApplication[]>(`${this.apiUrl}/status/${status}`);
  }

  updateStatus(id: number, statusUpdate: StatusUpdate): Observable<JobApplication> {
    return this.http.patch<JobApplication>(`${this.apiUrl}/${id}/status`, statusUpdate);
  }

  updateApplication(id: number, request: JobApplicationRequest): Observable<JobApplication> {
    return this.http.put<JobApplication>(`${this.apiUrl}/${id}`, request);
  }

  deleteApplication(id: number): Observable<string> {
    return this.http.delete<string>(`${this.apiUrl}/${id}`);
  }
}
