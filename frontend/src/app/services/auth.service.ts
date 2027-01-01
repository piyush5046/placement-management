import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap, timeout } from 'rxjs';

interface LoginResponse {
  message: string;
  token: string;
  type: string;
  studentId?: number;
  userId?: number;
  role?: string;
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
        if (response.userId) {
          localStorage.setItem('placement_user_id', String(response.userId));
        }
        if (response.role) {
          localStorage.setItem('placement_user_role', response.role);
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
    localStorage.removeItem('placement_user_id');
    localStorage.removeItem('placement_user_role');
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return localStorage.getItem(this.tokenKey);
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }

  getUserRole(): string | null {
    return localStorage.getItem('placement_user_role');
  }

  isAdmin(): boolean {
    return this.getUserRole() === 'ADMIN';
  }
}
