import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap, timeout } from 'rxjs';

interface LoginResponse {
  message: string;
  token: string;
  type: string;
  studentId?: number;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly apiUrl = 'http://localhost:8080/api/auth';
  private readonly tokenKey = 'placement_jwt';

  login(username: string, password: string): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${this.apiUrl}/login`, { username, password })
      .pipe(timeout(10000), tap(response => {
        localStorage.setItem(this.tokenKey, response.token);
        if (response.studentId) {
          localStorage.setItem('placement_student_id', String(response.studentId));
        }
      }));
  }

  register(username: string, email: string, password: string): Observable<unknown> {
    return this.http.post(`${this.apiUrl}/register`, {
      username,
      email,
      password,
    }).pipe(timeout(10000));
  }

  logout(): void {
    localStorage.removeItem(this.tokenKey);
    localStorage.removeItem('placement_student_id');
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return localStorage.getItem(this.tokenKey);
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }
}
