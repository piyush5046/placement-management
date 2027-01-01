import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface AuditLog {
  id: number;
  userId: number;
  username: string;
  action: string;
  entityType: string;
  entityId: number;
  oldValue: string;
  newValue: string;
  timestamp: string;
  description: string;
}

export interface AuditLogPage {
  content: AuditLog[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

@Injectable({
  providedIn: 'root'
})
export class AuditService {
  private apiUrl = 'http://localhost:8080/api/audit-logs';

  constructor(private http: HttpClient) {}

  logRoute(route: string): Observable<string> {
    return this.http.post<string>(`${this.apiUrl}/route?route=${encodeURIComponent(route)}`, {});
  }

  getRouteAuditLogs(page: number = 0, size: number = 10): Observable<AuditLogPage> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sort', 'timestamp,desc');
    
    return this.http.get<AuditLogPage>(`${this.apiUrl}/routes`, { params });
  }

  getUserRouteAuditLogs(userId: number, page: number = 0, size: number = 10): Observable<AuditLogPage> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sort', 'timestamp,desc');
    
    return this.http.get<AuditLogPage>(`${this.apiUrl}/routes/user/${userId}`, { params });
  }

  getAllAuditLogs(page: number = 0, size: number = 10): Observable<AuditLogPage> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sort', 'timestamp,desc');
    
    return this.http.get<AuditLogPage>(this.apiUrl, { params });
  }

  getAuditLogsByUser(userId: number, page: number = 0, size: number = 10): Observable<AuditLogPage> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sort', 'timestamp,desc');
    
    return this.http.get<AuditLogPage>(`${this.apiUrl}/user/${userId}`, { params });
  }

  getAuditLogsByEntityType(entityType: string, page: number = 0, size: number = 10): Observable<AuditLogPage> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sort', 'timestamp,desc');
    
    return this.http.get<AuditLogPage>(`${this.apiUrl}/entity-type/${entityType}`, { params });
  }

  getAuditLogsByAction(action: string, page: number = 0, size: number = 10): Observable<AuditLogPage> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sort', 'timestamp,desc');
    
    return this.http.get<AuditLogPage>(`${this.apiUrl}/action/${action}`, { params });
  }

  getAuditLogsByDateRange(startDate: string, endDate: string, page: number = 0, size: number = 10): Observable<AuditLogPage> {
    let params = new HttpParams()
      .set('startDate', startDate)
      .set('endDate', endDate)
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sort', 'timestamp,desc');
    
    return this.http.get<AuditLogPage>(`${this.apiUrl}/date-range`, { params });
  }

  getAuditLogsByEntity(entityType: string, entityId: number): Observable<AuditLog[]> {
    return this.http.get<AuditLog[]>(`${this.apiUrl}/entity/${entityType}/${entityId}`);
  }

  getAuditLogsByUserAndEntityType(userId: number, entityType: string): Observable<AuditLog[]> {
    return this.http.get<AuditLog[]>(`${this.apiUrl}/user/${userId}/entity-type/${entityType}`);
  }
}
