import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Batch {
  id: number;
  batchName: string;
  startDate: string;
  endDate: string;
  trainerName: string;
  course?: { id: number; courseName: string };
}

export interface BatchRequest {
  batchName: string;
  startDate: string;
  endDate: string;
  trainerName: string;
  courseId: number;
}

@Injectable({ providedIn: 'root' })
export class BatchService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/batches';

  getAll(): Observable<Batch[]> {
    return this.http.get<Batch[]>(this.apiUrl);
  }

  getById(id: number): Observable<Batch> {
    return this.http.get<Batch>(`${this.apiUrl}/${id}`);
  }

  getByCourse(courseId: number): Observable<Batch[]> {
    return this.http.get<Batch[]>(`${this.apiUrl}/course/${courseId}`);
  }

  create(request: BatchRequest): Observable<Batch> {
    return this.http.post<Batch>(this.apiUrl, request);
  }

  update(id: number, request: BatchRequest): Observable<Batch> {
    return this.http.put<Batch>(`${this.apiUrl}/${id}`, request);
  }

  delete(id: number): Observable<string> {
    return this.http.delete<string>(`${this.apiUrl}/${id}`);
  }
}
