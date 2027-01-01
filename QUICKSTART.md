# 🚀 Quick Start Guide

Get the Placement Management System up and running in 5 minutes!

---

## Prerequisites

Before you start, ensure you have:

- **Node.js 18+** - [Download](https://nodejs.org/)
- **Java 17 JDK** - [Download](https://adoptopenjdk.net/)
- **Maven 3.6+** - [Install Guide](https://maven.apache.org/)
- **MySQL 8.0+** - [Download](https://www.mysql.com/)
- **Git** - [Download](https://git-scm.com/)

### Verify Installation

```bash
node --version      # Should be v18+
java -version       # Should be Java 17+
mvn --version       # Should be 3.6+
mysql --version     # Should be 8.0+
```

---

## 1. Clone Repository

```bash
git clone https://github.com/piyush5046/placement-management.git
cd placement-management
```

---

## 2. Database Setup

### Create Database

```bash
mysql -u root -p
CREATE DATABASE placement_management;
EXIT;
```

Or use a GUI tool like MySQL Workbench.

---

## 3. Backend Setup (3 minutes)

```bash
cd backend/placement-management-backend

# Install dependencies
mvn clean install

# Run the application
mvn spring-boot:run
```

**Expected Output:**
```
Tomcat started on port(s): 8080 (http)
Started PlacementManagementApplication in X.XXX seconds
```

✅ Backend is running at `http://localhost:8080`

### Test Backend

```bash
curl http://localhost:8080/api/health
```

You should see:
```json
{ "status": "UP" }
```

---

## 4. Frontend Setup (2 minutes)

Open a new terminal and run:

```bash
cd frontend

# Install dependencies
npm install

# Start development server
ng serve
```

**Expected Output:**
```
✔ Compiled successfully
Application bundle generation complete
```

✅ Frontend is running at `http://localhost:4200`

### Open in Browser

1. Navigate to `http://localhost:4200`
2. You should see the login page

---

## 5. Login to System

### Test Credentials

#### Admin Account
- **Email**: admin@example.com
- **Password**: Admin@123

#### Student Account
- **Email**: student@example.com
- **Password**: Student@123

#### Recruiter Account
- **Email**: recruiter@example.com
- **Password**: Recruiter@123

### First Login

1. Click "Login" button
2. Enter credentials above
3. Click "Sign In"
4. You'll be redirected to the dashboard

---

## 6. Explore Features

### As Admin
- View all students and recruiters
- Post job openings
- Track applications
- View audit logs
- Generate reports

### As Student
- Browse available jobs
- Apply for positions
- Track application status
- Update profile
- View interview updates

### As Recruiter
- Post and manage jobs
- Review applications
- Update application status
- Schedule interviews
- View reports

---

## Quick Commands Reference

### Frontend Commands
```bash
cd frontend

npm install              # Install dependencies
ng serve               # Run development server (port 4200)
ng build               # Build for production
ng test                # Run unit tests
ng lint                # Run linter
ng e2e                 # Run end-to-end tests
```

### Backend Commands
```bash
cd backend/placement-management-backend

mvn clean install      # Install dependencies
mvn spring-boot:run    # Run application (port 8080)
mvn test               # Run tests
mvn clean package      # Create JAR file
```

### Database Commands
```bash
# Connect to MySQL
mysql -u root -p

# Create backup
mysqldump -u root -p placement_management > backup.sql

# Restore backup
mysql -u root -p placement_management < backup.sql
```

---

## Troubleshooting

### Frontend Won't Start

**Problem**: `ng: command not found`

```bash
# Solution: Install Angular CLI
npm install -g @angular/cli

# Or use npx
npx ng serve
```

### Backend Won't Start

**Problem**: `[ERROR] Could not find goal 'spring-boot:run'`

```bash
# Solution: Ensure Maven is in PATH
which mvn

# Or add to PATH manually
export PATH="$PATH:/path/to/maven/bin"
```

### Database Connection Error

**Problem**: `Access denied for user 'root'@'localhost'`

```bash
# Solution: Update application.properties
backend/placement-management-backend/src/main/resources/application.properties

# Change these lines:
spring.datasource.username=root
spring.datasource.password=your_password
```

### Port Already in Use

**Frontend (port 4200)**:
```bash
ng serve --port 4201
```

**Backend (port 8080)**:
Update `application.properties`:
```properties
server.port=8081
```

### MySQL Not Running

```bash
# Start MySQL service
# On macOS
brew services start mysql

# On Linux
sudo systemctl start mysql

# On Windows
net start MySQL80
```

---

## What's Included

### Backend Services
- ✅ Authentication & Authorization
- ✅ User Management
- ✅ Job Posting CRUD
- ✅ Application Management
- ✅ Audit Logging
- ✅ Reports & Analytics
- ✅ Admin Dashboard
- ✅ Role-Based Access Control

### Frontend Features
- ✅ Login & Registration
- ✅ Student Dashboard
- ✅ Admin Dashboard
- ✅ Job Browse & Search
- ✅ Job Application
- ✅ Profile Management
- ✅ Audit Logs Viewer
- ✅ Reports Dashboard

### Database
- ✅ MySQL 8.0
- ✅ Automated Schema Creation
- ✅ Data Relationships
- ✅ Indexes for Performance

---

## Next Steps

After getting started:

1. **Read the README**: Full documentation
   ```
   cat README.md
   ```

2. **Review Architecture**: Understand system design
   ```
   cat ARCHITECTURE.md
   ```

3. **Check Contributing Guide**: How to contribute
   ```
   cat CONTRIBUTING.md
   ```

4. **Review API Documentation**: All endpoints
   ```
   See README.md API Documentation section
   ```

5. **Deploy**: Use deployment guide
   ```
   cat DEPLOYMENT_GUIDE.md
   ```

---

## API Quick Reference

### Authentication
```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "Admin@123"
  }'
```

### Jobs
```bash
# Get all jobs
curl http://localhost:8080/api/jobs

# Create job (requires auth & admin role)
curl -X POST http://localhost:8080/api/jobs \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Software Engineer",
    "description": "Join our team",
    "salary": 100000
  }'
```

### Applications
```bash
# Get my applications
curl http://localhost:8080/api/applications/my \
  -H "Authorization: Bearer YOUR_TOKEN"

# Apply for job
curl -X POST http://localhost:8080/api/applications \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "jobId": 1
  }'
```

---

## Common Issues

### Empty Dashboard
- Ensure you're logged in correctly
- Check browser console for errors
- Verify backend is running (http://localhost:8080)

### Jobs Not Showing
- Login as admin and create a job first
- Check if database has any data
- Verify database connection

### Application Errors
- Check browser console (F12)
- Check backend logs for errors
- Verify all services are running

### Build Errors
- Delete `node_modules` and `package-lock.json`, then `npm install`
- Run `mvn clean install` for backend
- Ensure Node/Java versions are correct

---

## Getting Help

1. **Check Documentation**
   - README.md - Full project documentation
   - ARCHITECTURE.md - System design
   - CONTRIBUTING.md - Development guide

2. **GitHub Issues**
   - Search existing issues
   - Create new issue if needed

3. **Discussions**
   - General questions
   - Feature requests
   - Best practices

---

## What to Do Now

1. ✅ Verify backend is running on `http://localhost:8080`
2. ✅ Verify frontend is running on `http://localhost:4200`
3. ✅ Login with test credentials
4. ✅ Explore the application
5. ✅ Read the full README.md
6. ✅ Check out the documentation files

---

## Success Checklist

- [ ] Cloned repository
- [ ] Created database
- [ ] Backend running on port 8080
- [ ] Frontend running on port 4200
- [ ] Logged in successfully
- [ ] Dashboard loads correctly
- [ ] Can browse jobs
- [ ] Can view applications

---

**Congratulations!** 🎉 Your Placement Management System is up and running!

For detailed documentation, visit the GitHub repository or read the comprehensive README.md file.

---

**Need Help?**
- 📖 Read Documentation
- 🐛 Check GitHub Issues
- 💬 Start a Discussion
- 📧 Contact Maintainers

**Enjoy using Placement Management System!** ✨

---

**Last Updated**: January 1, 2024
**Version**: 1.0
