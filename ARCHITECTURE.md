# 🏗️ Architecture Guide

High-level architecture overview and design patterns of the Placement Management System.

---

## Table of Contents

1. [System Architecture](#system-architecture)
2. [Technology Stack](#technology-stack)
3. [Folder Structure](#folder-structure)
4. [Component Design](#component-design)
5. [API Architecture](#api-architecture)
6. [Database Design](#database-design)
7. [Authentication & Authorization](#authentication--authorization)
8. [Caching Strategy](#caching-strategy)
9. [Error Handling](#error-handling)
10. [Performance Optimization](#performance-optimization)

---

## System Architecture

### Microservices Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     Client Layer (Web Browser)              │
└─────────────────────┬───────────────────────────────────────┘
                      │ HTTP/HTTPS
                      ▼
┌─────────────────────────────────────────────────────────────┐
│          Frontend (Angular Standalone Components)           │
│  ┌─────────────────┐  ┌──────────────┐  ┌───────────────┐  │
│  │ Dashboard Pages │  │ Admin Panel  │  │ Student Pages │  │
│  └─────────────────┘  └──────────────┘  └───────────────┘  │
└─────────────────────┬───────────────────────────────────────┘
                      │ REST API Calls
                      ▼
┌─────────────────────────────────────────────────────────────┐
│      Backend (Spring Boot Microservices)                    │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │ Auth Service │  │ Job Service  │  │ Student Srvc │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │ Audit Logs   │  │ Applications │  │ Admin Mgmt   │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
└─────────────────────┬───────────────────────────────────────┘
                      │ SQL Queries
                      ▼
┌─────────────────────────────────────────────────────────────┐
│          Database Layer (MySQL 8.0)                         │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐    │
│  │  Users   │  │   Jobs   │  │  Audit   │  │  Reports │    │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘    │
└─────────────────────────────────────────────────────────────┘
```

### Request Flow

```
User Request
    ↓
Angular Component (Route Guard checks)
    ↓
HTTP Interceptor (JWT Token added)
    ↓
REST API Endpoint (Spring Controller)
    ↓
Authentication Filter (JWT Validation)
    ↓
Authorization Check (Role-based Access)
    ↓
Service Layer (Business Logic)
    ↓
Repository Layer (Data Access)
    ↓
MySQL Database
    ↓
Response → Audit Log → HTTP Response → Component Update
```

---

## Technology Stack

### Frontend
- **Framework**: Angular 17+ (Standalone Components)
- **Language**: TypeScript
- **Styling**: CSS3, Bootstrap 5
- **HTTP**: HttpClientModule, Interceptors
- **State Management**: Services with RxJS
- **Routing**: Standalone Routes with Guards

### Backend
- **Framework**: Spring Boot 3.x
- **Language**: Java 17
- **Database ORM**: JPA/Hibernate
- **Security**: Spring Security, JWT
- **API**: REST with HTTP status codes
- **Build**: Maven

### Database
- **System**: MySQL 8.0
- **Connection Pool**: HikariCP
- **Schema Management**: Hibernate DDL auto

### Infrastructure
- **Containerization**: Docker & Docker Compose
- **Orchestration**: Kubernetes (optional)
- **CI/CD**: GitHub Actions
- **Version Control**: Git

---

## Folder Structure

### Frontend Structure
```
frontend/
├── src/
│   ├── app/
│   │   ├── components/
│   │   │   ├── auth/
│   │   │   │   ├── login/
│   │   │   │   ├── register/
│   │   │   │   └── logout/
│   │   │   ├── common/
│   │   │   │   ├── navbar/
│   │   │   │   ├── sidebar/
│   │   │   │   └── footer/
│   │   │   └── shared/
│   │   │       └── [reusable components]
│   │   ├── pages/
│   │   │   ├── admin-dashboard/
│   │   │   ├── student-dashboard/
│   │   │   ├── jobs/
│   │   │   ├── applications/
│   │   │   ├── profile/
│   │   │   ├── audit-logs/
│   │   │   ├── applications-status/
│   │   │   └── reports/
│   │   ├── services/
│   │   │   ├── auth.service.ts
│   │   │   ├── job.service.ts
│   │   │   ├── application.service.ts
│   │   │   ├── student.service.ts
│   │   │   ├── audit.service.ts
│   │   │   └── notification.service.ts
│   │   ├── guards/
│   │   │   ├── auth.guard.ts
│   │   │   └── role.guard.ts
│   │   ├── interceptors/
│   │   │   ├── auth.interceptor.ts
│   │   │   └── route-audit.interceptor.ts
│   │   ├── models/
│   │   │   ├── user.model.ts
│   │   │   ├── job.model.ts
│   │   │   ├── application.model.ts
│   │   │   └── audit-log.model.ts
│   │   ├── app.routes.ts
│   │   └── app.ts
│   ├── assets/
│   ├── styles/
│   └── main.ts
├── package.json
├── angular.json
└── tsconfig.json

backend/
├── src/
│   ├── main/
│   │   ├── java/com/example/placement/
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── JwtConfig.java
│   │   │   │   └── CorsConfig.java
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── JobController.java
│   │   │   │   ├── ApplicationController.java
│   │   │   │   ├── StudentController.java
│   │   │   │   ├── AdminController.java
│   │   │   │   ├── AuditLogController.java
│   │   │   │   └── ReportController.java
│   │   │   ├── service/
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── JobService.java
│   │   │   │   ├── ApplicationService.java
│   │   │   │   ├── StudentService.java
│   │   │   │   ├── AuditService.java
│   │   │   │   └── ReportService.java
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── JobRepository.java
│   │   │   │   ├── ApplicationRepository.java
│   │   │   │   ├── AuditLogRepository.java
│   │   │   │   └── ReportRepository.java
│   │   │   ├── entity/
│   │   │   │   ├── User.java
│   │   │   │   ├── Job.java
│   │   │   │   ├── Application.java
│   │   │   │   ├── AuditLog.java
│   │   │   │   └── Report.java
│   │   │   ├── dto/
│   │   │   │   ├── UserDTO.java
│   │   │   │   ├── JobDTO.java
│   │   │   │   ├── ApplicationDTO.java
│   │   │   │   └── AuditLogDTO.java
│   │   │   ├── exception/
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   ├── UnauthorizedException.java
│   │   │   │   └── ValidationException.java
│   │   │   ├── security/
│   │   │   │   ├── JwtProvider.java
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   └── CustomUserDetailsService.java
│   │   │   ├── aspect/
│   │   │   │   ├── AuditAspect.java
│   │   │   │   └── LoggingAspect.java
│   │   │   └── PlacementManagementApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application-dev.properties
│   │       ├── application-prod.properties
│   │       └── db/migration/
│   └── test/
│       └── java/com/example/placement/
├── pom.xml
└── Dockerfile
```

---

## Component Design

### Frontend Component Architecture

```
App (Root Component)
├── Navbar (Always visible)
├── Router Outlet (Page content)
│   ├── LoginComponent
│   ├── DashboardComponent
│   │   ├── StudentDashboardComponent
│   │   └── AdminDashboardComponent
│   │       ├── ApplicationsStatusComponent
│   │       ├── JobManagementComponent
│   │       └── ReportsComponent
│   ├── ProfileComponent
│   ├── JobsComponent
│   ├── ApplicationsComponent
│   ├── AuditLogsComponent
│   └── ReportsComponent
└── Footer (Always visible)
```

### Backend Service Architecture

```
Spring Boot Application
├── Security Layer
│   ├── JwtAuthenticationFilter
│   ├── CustomUserDetailsService
│   └── SecurityConfig
├── Controller Layer (HTTP Endpoints)
│   └── Request Handling & Validation
├── Service Layer (Business Logic)
│   ├── AuthService
│   ├── JobService
│   ├── ApplicationService
│   └── AuditService
├── Repository Layer (Data Access)
│   └── JPA Repositories
├── Entity Layer (Domain Models)
│   └── JPA Entities with Relationships
└── Cross-Cutting Concerns
    ├── AuditAspect (Method-level Logging)
    ├── Exception Handling
    └── Response Formatting
```

---

## API Architecture

### RESTful Design Principles

```
GET    /api/jobs              → List all jobs
GET    /api/jobs/:id          → Get specific job
POST   /api/jobs              → Create new job
PUT    /api/jobs/:id          → Update job
DELETE /api/jobs/:id          → Delete job

GET    /api/applications      → List applications
POST   /api/applications      → Apply for job
PUT    /api/applications/:id  → Update application
GET    /api/applications/:id  → Get application details

GET    /api/users/:id         → User profile
PUT    /api/users/:id         → Update profile

GET    /api/audit-logs        → View audit logs
GET    /api/audit-logs/route  → View route logs
```

### Response Format

```json
{
  "success": true,
  "message": "Operation successful",
  "data": {
    "id": 1,
    "name": "Job Title",
    "description": "Job description"
  },
  "timestamp": "2024-01-01T12:00:00Z",
  "statusCode": 200
}
```

### Error Response Format

```json
{
  "success": false,
  "message": "Resource not found",
  "error": "Job with ID 999 not found",
  "statusCode": 404,
  "timestamp": "2024-01-01T12:00:00Z"
}
```

---

## Database Design

### Entity Relationship Diagram

```
Users (1) ──── (N) Jobs
  ├─ id
  ├─ email
  ├─ password
  ├─ name
  ├─ role
  └─ createdAt

Jobs (1) ──── (N) Applications
  ├─ id
  ├─ title
  ├─ description
  ├─ companyId
  ├─ salary
  └─ createdAt

Applications (N) ──── (1) Users
  ├─ id
  ├─ jobId
  ├─ userId
  ├─ status
  └─ appliedAt

AuditLogs
  ├─ id
  ├─ userId
  ├─ action
  ├─ entityType
  ├─ entityId
  ├─ oldValue
  ├─ newValue
  └─ timestamp
```

### Key Indexes

```sql
-- Performance optimization indexes
CREATE INDEX idx_user_email ON users(email) UNIQUE;
CREATE INDEX idx_job_company ON jobs(companyId);
CREATE INDEX idx_app_user ON applications(userId);
CREATE INDEX idx_app_job ON applications(jobId);
CREATE INDEX idx_app_status ON applications(status);
CREATE INDEX idx_audit_user ON audit_logs(userId);
CREATE INDEX idx_audit_action ON audit_logs(action);
CREATE INDEX idx_audit_timestamp ON audit_logs(timestamp);
```

---

## Authentication & Authorization

### JWT Flow

```
1. User Login (credentials)
   ↓
2. AuthService validates credentials
   ↓
3. Generate JWT token (header.payload.signature)
   ↓
4. Token stored in localStorage (frontend)
   ↓
5. Token sent in Authorization header (every request)
   ↓
6. JwtAuthenticationFilter validates token
   ↓
7. Set authentication in SecurityContext
   ↓
8. Request proceeds to protected endpoint
```

### Role-Based Access Control (RBAC)

```
Public Routes:
  - GET /api/jobs
  - POST /api/auth/login
  - POST /api/auth/register

Student Routes (@PreAuthorize("hasRole('STUDENT')"))
  - GET /api/profile
  - POST /api/applications
  - GET /api/applications/my
  - GET /api/audit-logs/my

Admin Routes (@PreAuthorize("hasRole('ADMIN')"))
  - POST /api/jobs
  - PUT /api/jobs/:id
  - DELETE /api/jobs/:id
  - GET /api/applications
  - GET /api/audit-logs
  - PUT /api/applications/:id/status
```

---

## Caching Strategy

### Application-Level Caching

```
Frontend (Service Level):
  └─ In-Memory Cache using RxJS BehaviorSubject
     ├─ User profile (invalidate on logout)
     ├─ Job list (invalidate on new job)
     └─ Application status (invalidate on update)

Backend (Service Level):
  └─ Spring Cache Abstraction
     ├─ @Cacheable for read-heavy operations
     ├─ @CacheEvict for invalidation
     └─ Cache invalidation on data changes
```

---

## Error Handling

### Global Exception Handler

```
Exception Hierarchy:
├── ResourceNotFoundException (404)
├── UnauthorizedException (401)
├── ForbiddenException (403)
├── ValidationException (400)
└── InternalServerException (500)

All exceptions caught by:
└─ GlobalExceptionHandler.java
   ├─ Logs exception
   ├─ Formats response
   └─ Returns appropriate HTTP status
```

### Frontend Error Handling

```
HTTP Error Interceptor:
├── 401 (Unauthorized) → Redirect to login
├── 403 (Forbidden) → Show error message
├── 404 (Not Found) → Show not found message
├── 5xx (Server Error) → Show generic error
└─ Audit log error response
```

---

## Performance Optimization

### Database Optimization

1. **Indexing Strategy**
   - Composite indexes on frequently searched fields
   - Index foreign keys for joins
   - Regular index analysis and optimization

2. **Query Optimization**
   - Use pagination for large result sets
   - Lazy loading for related entities
   - Projection queries for specific columns

3. **Caching**
   - Cache frequently accessed data
   - Implement cache invalidation strategy
   - Use Redis for distributed caching

### Frontend Optimization

1. **Bundle Size**
   - Tree-shaking of unused code
   - Lazy-loading routes
   - AOT compilation
   - Minification and compression

2. **Change Detection**
   - OnPush strategy for components
   - TrackBy function in *ngFor
   - Unsubscribe from observables

3. **API Calls**
   - Request debouncing for search
   - Request cancellation on component destroy
   - HTTP client caching

### Backend Optimization

1. **Database Connection**
   - Connection pooling with HikariCP
   - Connection timeout configuration
   - Statement caching

2. **API Response**
   - GZIP compression
   - HTTP caching headers
   - DTO mapping for specific fields

---

## Security Architecture

### Layered Security

```
Layer 1: HTTPS/TLS
  └─ Encrypted communication

Layer 2: CORS
  └─ Restricted origin access

Layer 3: Authentication (JWT)
  └─ User identity verification

Layer 4: Authorization (RBAC)
  └─ Permission-based access

Layer 5: Input Validation
  └─ Data sanitization

Layer 6: SQL Injection Prevention
  └─ Parameterized queries with JPA

Layer 7: Audit Logging
  └─ Track all changes
```

---

## Deployment Architecture

### Development Environment
```
Developer Machine
├── Frontend (npm start)
├── Backend (Maven run)
└── MySQL (Local or Docker)
```

### Production Environment
```
Docker/Kubernetes
├── Frontend Container
│   └─ Nginx + Angular Build
├── Backend Container
│   └─ Java Runtime
└── MySQL Container
    └─ Persistent Volume
```

---

**Last Updated**: January 1, 2024
**Version**: 1.0
