# Placement Management System

A full-stack web app for running a college's training and placement drive. Students browse courses and jobs and apply for openings; trainers record attendance and assessments; admins manage courses, batches and job postings.

The web app currently covers registration, login, browsing, applying for jobs and viewing records. Admin and Trainer actions, and editing or deleting applications, are available through the REST API.

## Features

- Register and log in with JWT-based authentication
- Three roles: **Admin**, **Trainer** and **Student** (new registrations are students)
- Courses and batches, with student enrollments
- Job postings, searchable by title, location and company
- Job applications with status tracking
- Attendance records per enrollment and date
- Assessments and results per enrollment

## Who can do what

| Area | Admin | Trainer | Student |
| --- | --- | --- | --- |
| Courses | View, add, edit, delete | View | View |
| Batches | View, add, edit, delete | View, add, edit, delete | View |
| Jobs | View, add, edit, delete | View | View |
| Job applications | View, add, edit, delete | View | Own only: view, add, edit, delete (not status) |
| Enrollments | View, add, edit, delete | View | View own |
| Student profiles | Add | No access | No access |
| Attendance and assessments | View, add, edit, delete | View, add, edit, delete | View |

## Tech stack

| Part | Technology |
| --- | --- |
| Frontend | Angular 22, TypeScript, RxJS |
| Backend | Java 17, Spring Boot 4, Spring Security, Spring Data JPA |
| Database | MySQL |
| Authentication | JSON Web Tokens (jjwt) |

## Project structure

- `frontend/`: Angular app (pages, services, guards, interceptors)
- `backend/placement-management-backend/`: Spring Boot REST API (controllers, services, repositories, entities, security)

## Getting started

### You need

- Java 17 or newer
- Node.js and npm
- MySQL running on your machine

### 1. Create the database

```sql
CREATE DATABASE placement_db;
```

The tables are created automatically the first time the backend starts.

### 2. Configure the backend

```bash
cd backend/placement-management-backend/src/main/resources
cp application.properties.example application.properties
```

Open `application.properties` and fill in your MySQL password and a long random value for `jwt.secret`. This file is ignored by Git, so your password stays on your machine.

### 3. Run the backend

```bash
cd backend/placement-management-backend
./mvnw spring-boot:run
```

The API starts at `http://localhost:8080`.

### 4. Run the frontend

```bash
cd frontend
npm install
npm start
```

Open `http://localhost:4200` in your browser.

### 5. Create an Admin or Trainer

Registration always creates a Student. To change a role, register the account, then run this in MySQL:

```sql
USE placement_db;
UPDATE users SET role = 'ADMIN' WHERE username = 'your-username';
```

Use `'TRAINER'` for a trainer, then log in again.

## API overview

All routes except `/api/auth/**` need an `Authorization: Bearer <token>` header.

| Route | Purpose |
| --- | --- |
| `POST /api/auth/register` | Create an account |
| `POST /api/auth/login` | Log in and receive a token |
| `/api/courses` | Courses |
| `/api/batches` | Batches, also by course |
| `POST /api/students` | Create a student profile (Admin only) |
| `/api/enrollments` | Enrollments, also by student or batch |
| `/api/jobs` | Jobs, with search by title, location and company |
| `/api/applications` | Job applications, also by student, job or status |
| `/api/attendance` | Attendance, also by enrollment or date |
| `/api/assessments` | Assessments, also by enrollment or result |

## Author

Piyush Kapile — [github.com/piyush5046](https://github.com/piyush5046)
