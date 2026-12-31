import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Assessment {
  id: number;
  assessmentName: string;
  marks: number;
  totalMarks: number;
  assessmentDate: string;
  result: string;
}

@Injectable({ providedIn: 'root' })
export class AssessmentService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/assessments';

  getByEnrollment(enrollmentId: number): Observable<Assessment[]> {
    return this.http.get<Assessment[]>(`${this.apiUrl}/enrollment/${enrollmentId}`);
  }
}
