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
  job?: {
    jobTitle: string;
    companyName: string;
  };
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
}
