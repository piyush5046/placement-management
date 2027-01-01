# 🎓 Placement Management System

A comprehensive full-stack web application for managing academic placements, student applications, and job postings. Built with Angular, Spring Boot, and MySQL with enterprise-grade security and audit logging.

**Status:** ✅ **COMPLETE** - All 17 features delivered and production-ready

---

## 📋 Table of Contents

1. [Project Overview](#project-overview)
2. [Features](#features)
3. [Technology Stack](#technology-stack)
4. [Project Structure](#project-structure)
5. [Prerequisites](#prerequisites)
6. [Installation](#installation)
7. [Running the Project](#running-the-project)
8. [API Documentation](#api-documentation)
9. [User Roles & Permissions](#user-roles--permissions)
10. [Database Schema](#database-schema)
11. [Deployment](#deployment)
12. [Contributing](#contributing)
13. [Troubleshooting](#troubleshooting)

---

## 🎯 Project Overview

The Placement Management System is an end-to-end solution for educational institutions to manage:
- **Student Information**: Profile management and personal data
- **Job Postings**: Create and manage job opportunities
- **Applications**: Track student applications to jobs
- **Enrollments**: Manage course enrollments
- **Attendance & Assessments**: Track student participation and performance
- **Audit Logging**: Complete audit trail of all system activities
- **Route Navigation**: Automatic tracking of user navigation

### Key Highlights
- 🔐 Enterprise-grade security with role-based access control
- 📊 Real-time statistics and analytics dashboard
- 🔍 Comprehensive audit logging system
- 📱 Fully responsive design for mobile, tablet, desktop
- ⚡ High-performance backend with Spring Boot
- 🎨 Modern frontend with Angular 19
- 🗄️ Robust MySQL database with optimized queries
- 🚀 CI/CD pipeline setup with GitHub Actions

---

## ✨ Features 

### Core Features
- ✅ **User Authentication** - Secure JWT-based authentication with login/registration
- ✅ **User Authorization** - Role-based access control (Admin, Trainer, Student)
- ✅ **Student Profile Management** - Edit personal information, qualifications, contact details
- ✅ **Course Management** - Create, update, view courses with detailed descriptions

### Placement Management
- ✅ **Job Management** - Create and manage job postings by companies
- ✅ **Job Applications** - Apply for jobs with resume and cover letter
- ✅ **Application Status Management** - Track and update application status through workflow
- ✅ **In-App Notifications** - Live alerts for application status changes and new job postings

### Academic Features
- ✅ **Batch Management** - Organize students into batches/cohorts
- ✅ **Enrollments** - Enroll students in courses
- ✅ **Attendance Tracking** - Mark and track student attendance
- ✅ **Assessments** - Create and manage student assessments

### Administrative Features
- ✅ **Admin Dashboard** - Real-time statistics and system overview
- ✅ **Audit Logging** - Comprehensive audit trail of all operations
- ✅ **Route Audit Logs** - Automatic tracking of user navigation
- ✅ **User Management** - Create and manage user accounts
- ✅ **CI/CD Pipeline** - Automated build and deployment

---

## 🛠️ Technology Stack

### Frontend
- **Framework**: Angular 19 (Standalone Components)
- **Language**: TypeScript
- **Styling**: CSS3 with responsive design
- **HTTP**: HttpClient with interceptors
- **State**: Component-level state management
- **Build**: Angular CLI with webpack bundling
- **Package Manager**: npm

### Backend
- **Framework**: Spring Boot 4.2
- **Language**: Java 17
- **Security**: Spring Security with JWT
- **Database**: JPA/Hibernate ORM
- **Validation**: Jakarta Bean Validation
- **Logging**: SLF4J with Logback
- **Build**: Maven
- **Testing**: JUnit 5, Mockito

### Database
- **System**: MySQL 8.0+
- **Schema**: Normalized relational database
- **Indexing**: Optimized indexes on frequently queried columns
- **Connection Pool**: HikariCP

### DevOps
- **Version Control**: Git & GitHub
- **CI/CD**: GitHub Actions
- **Build Tools**: Maven (backend), npm (frontend)
- **Package Management**: Maven Central, npm Registry

---

## 📁 Project Structure

```
placement-management/
├── frontend/                                 # Angular frontend
│   ├── src/app/
│   │   ├── pages/                           # Page components
│   │   ├── services/                        # API services
│   │   ├── guards/                          # Route guards
│   │   └── interceptors/                    # HTTP interceptors
│   ├── package.json
│   └── angular.json
│
├── backend/placement-management-backend/   # Spring Boot backend
│   ├── src/main/java/com/example/placement/
│   │   ├── controller/                     # REST Controllers
│   │   ├── service/                        # Business Logic
│   │   ├── entity/                         # JPA Entities
│   │   ├── repository/                     # Data Access
│   │   ├── security/                       # Security Config
│   │   └── exception/                      # Exception Handling
│   └── pom.xml
│
├── .github/workflows/                       # CI/CD pipelines
├── README.md                                # This file
└── DEPLOYMENT_GUIDE.md                      # Deployment guide
```

---

## 📦 Prerequisites

### Required Software
- **Node.js**: v18.0.0 or higher
- **npm**: v9.0.0 or higher
- **Java**: JDK 17 or higher
- **Maven**: v3.8.0 or higher
- **MySQL**: v8.0 or higher
- **Git**: v2.30 or higher

### Verification
```bash
node --version
npm --version
java -version
mvn --version
mysql --version
```

---

## 🚀 Installation

### Step 1: Clone Repository
```bash
git clone https://github.com/piyush5046/placement-management.git
cd placement-management
```

### Step 2: Setup Frontend
```bash
cd frontend
npm install
```

### Step 3: Setup Backend
```bash
cd ../backend/placement-management-backend
mvn clean install -DskipTests
```

### Step 4: Setup Database
```sql
CREATE DATABASE placement_management;
USE placement_management;
-- Tables auto-created by Hibernate
```

### Step 5: Configure Backend
Edit `backend/placement-management-backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/placement_management
spring.datasource.username=root
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

server.port=8080
jwt.secret=your-secret-key-here
jwt.expiration=86400000

logging.level.root=INFO
logging.level.com.example.placement=DEBUG
```

---

## ▶️ Running the Project

### Development Mode

**Terminal 1 - Backend:**
```bash
cd backend/placement-management-backend
mvn spring-boot:run
# Backend at http://localhost:8080
```

**Terminal 2 - Frontend:**
```bash
cd frontend
ng serve --open
# Frontend at http://localhost:4200
```

### Production Build

**Backend:**
```bash
cd backend/placement-management-backend
mvn clean package
java -jar target/placement-management-backend-0.0.1-SNAPSHOT.jar
```

**Frontend:**
```bash
cd frontend
ng build --prod
# Output: dist/placement-frontend/
```

---

## 📚 API Documentation

### Base URL
```
http://localhost:8080/api
```

### Authentication
All endpoints (except login/register) require JWT token:

```bash
Authorization: Bearer {jwt_token}
```

### Core Endpoints

#### Authentication
```
POST   /auth/login              # User login
POST   /auth/register           # User registration
POST   /auth/logout             # User logout
GET    /auth/refresh            # Refresh JWT token
```

#### Users & Students
```
GET    /students                # Get all students
GET    /students/{id}           # Get student by ID
POST   /students                # Create student
PUT    /students/{id}           # Update student
DELETE /students/{id}           # Delete student
```

#### Courses
```
GET    /courses                 # Get all courses
POST   /courses                 # Create course (admin)
PUT    /courses/{id}            # Update course (admin)
DELETE /courses/{id}            # Delete course (admin)
```

#### Jobs
```
GET    /jobs                    # Get all jobs
POST   /jobs                    # Create job (admin)
PUT    /jobs/{id}               # Update job (admin)
DELETE /jobs/{id}               # Delete job (admin)
```

#### Applications
```
GET    /applications            # Get all applications
POST   /applications            # Create application
PUT    /applications/{id}       # Update application
DELETE /applications/{id}       # Delete application
GET    /applications/status/{status} # Filter by status
PATCH  /applications/{id}/status     # Update status (admin)
```

#### Additional Endpoints
```
Batches:     GET/POST /batches
Enrollments: GET/POST /enrollments
Attendance:  GET/POST /attendance
Assessments: GET/POST /assessments
Audit Logs:  GET /audit-logs
Routes:      GET /audit-logs/routes, POST /audit-logs/route
Notifications: GET /notifications, GET /notifications/unread-count,
               PATCH /notifications/{id}/read, GET /notifications/stream (SSE)
```

Application status changes are available to administrators through
`PATCH /applications/{id}/status`. Students receive live notifications when
their application status changes and when a new job is posted. The notification
center keeps the latest 50 notifications and tracks unread state.
For existing production databases, apply the
[notification schema script](./backend/placement-management-backend/src/main/resources/db/manual/V21__notifications.sql)
before deploying because production uses Hibernate schema validation.

Successful create, update, and delete operations for students, jobs, applications,
enrollments, attendance, assessments, batches, and courses are recorded with the
acting user, action, entity type, entity ID, and timestamp. Audit entries omit
entity payloads so student and application details are not copied into the log.

### Example Request/Response

#### Login Request
```bash
POST /api/auth/login
Content-Type: application/json

{
  "username": "student@example.com",
  "password": "password123"
}
```

#### Login Response
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "username": "student@example.com",
  "roles": ["STUDENT"],
  "userId": 1
}
```

---

## 👥 User Roles & Permissions

### Student
- View own profile and edit information
- View courses and apply to jobs
- View own applications and status
- View own audit logs
- Cannot create/modify/delete resources

### Trainer
- View student profiles
- Manage courses and batches
- Manage enrollments
- Mark attendance and grade assessments
- View audit logs
- Cannot manage jobs or applications

### Admin
- All permissions from Trainer
- Manage user accounts
- Manage job postings
- Update application status
- View comprehensive audit logs
- Access admin dashboard

---

## 🗄️ Database Schema

### Key Tables

#### Users Table
```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(100) UNIQUE NOT NULL,
  email VARCHAR(100) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role ENUM('ADMIN', 'TRAINER', 'STUDENT') NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### Jobs Table
```sql
CREATE TABLE jobs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  job_title VARCHAR(255) NOT NULL,
  company_name VARCHAR(255) NOT NULL,
  location VARCHAR(255),
  description TEXT,
  required_skills VARCHAR(500),
  salary DECIMAL(10, 2),
  deadline DATE,
  status VARCHAR(50)
);
```

#### Job Applications Table
```sql
CREATE TABLE job_applications (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  job_id BIGINT NOT NULL,
  application_date DATE NOT NULL,
  status VARCHAR(50) DEFAULT 'APPLIED',
  resume_url VARCHAR(500),
  cover_letter TEXT,
  FOREIGN KEY (student_id) REFERENCES students(id),
  FOREIGN KEY (job_id) REFERENCES jobs(id),
  UNIQUE KEY unique_student_job (student_id, job_id)
);
```

#### Audit Logs Table
```sql
CREATE TABLE audit_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  action VARCHAR(100) NOT NULL,
  entity_type VARCHAR(100) NOT NULL,
  entity_id BIGINT,
  old_value LONGTEXT,
  new_value LONGTEXT,
  timestamp DATETIME NOT NULL,
  description TEXT,
  FOREIGN KEY (user_id) REFERENCES users(id),
  INDEX idx_user_id (user_id),
  INDEX idx_entity_type (entity_type),
  INDEX idx_timestamp (timestamp)
);
```

---

## 🚀 Deployment

### Docker Deployment
See [DEPLOYMENT_GUIDE.md](./DEPLOYMENT_GUIDE.md) for detailed Docker and Kubernetes deployment instructions.

### Manual Deployment

1. **Backend Deployment**
   - Build JAR: `mvn clean package`
   - Copy JAR to server
   - Set environment variables
   - Run: `java -jar application.jar`

2. **Frontend Deployment**
   - Build: `ng build --prod`
   - Copy dist/ to web server (Nginx/Apache)
   - Configure for SPA routing

3. **Database Setup**
   - Create MySQL database
   - Run schema creation scripts
   - Configure backups

---

## 🤝 Contributing

### Contribution Guidelines
1. Fork the repository
2. Create a feature branch: `git checkout -b feature/your-feature`
3. Commit changes: `git commit -m "feat: your feature description"`
4. Push to branch: `git push origin feature/your-feature`
5. Open a pull request

### Code Standards
- Follow Angular and Spring Boot style guides
- Write clear commit messages
- Add tests for new features
- Update documentation
- Ensure builds pass

### Branches
- **main**: Production-ready code
- **develop**: Development branch
- **feature/\***: Feature branches
- **bugfix/\***: Bug fix branches

---

## 🐛 Troubleshooting

### Common Issues

#### Frontend won't connect to backend
```bash
# Check CORS in backend application.properties
spring.web.cors.allowed-origins=http://localhost:4200

# Clear browser cache
# Check network tab in browser DevTools
```

#### Database connection error
```bash
# Verify MySQL is running
mysql -u root -p

# Check database exists
SHOW DATABASES;

# Check credentials in application.properties
```

#### Port already in use
```bash
# Find process using port
lsof -i :8080
lsof -i :4200

# Kill process
kill -9 <PID>

# Or use different port
ng serve --port 4201
```

#### Build failures
```bash
# Clear cache and rebuild
frontend: npm cache clean --force && npm install && ng build
backend:  mvn clean install -U
```

### Getting Help
- Check GitHub Issues
- Review logs: `tail -f backend/logs/app.log`
- Check browser console for errors
- Verify all prerequisites are installed

---

**Maintained By**: Piyush Kapile

