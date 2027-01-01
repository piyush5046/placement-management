# Quick Deployment Checklist
# Placement Management System - v1.0.0

## Pre-Deployment Checklist

### Infrastructure Requirements
- [ ] Linux/Ubuntu server (18.04+) or Docker-capable host
- [ ] At least 4GB RAM for production
- [ ] At least 20GB disk space
- [ ] Internet connectivity for package downloads
- [ ] SSH access to deployment server
- [ ] Domain name configured and pointing to server

### Software Prerequisites
- [ ] Docker installed (20.10+)
- [ ] Docker Compose installed (2.0+)
- [ ] Git installed for version control
- [ ] MySQL client tools (optional, for manual operations)
- [ ] Nginx/Apache (if using reverse proxy)

### Security Setup
- [ ] SSL/TLS certificates obtained (Let's Encrypt or purchased)
- [ ] Firewall rules configured
  - [ ] Port 80 (HTTP) open
  - [ ] Port 443 (HTTPS) open
  - [ ] SSH port (22) restricted to known IPs
  - [ ] Port 3306 (MySQL) closed to public
  - [ ] Port 8080 (Backend) closed to public
- [ ] Network security groups configured
- [ ] WAF (Web Application Firewall) rules configured

### Configuration Preparation
- [ ] .env.production file created
- [ ] Database credentials configured
- [ ] JWT secrets generated
- [ ] API endpoints configured
- [ ] Email configuration (if needed)
- [ ] Logging configuration set
- [ ] Backup strategy planned

### Data Preparation
- [ ] Database migration plan created
- [ ] Backup of existing data taken
- [ ] Migration scripts tested
- [ ] Rollback procedures documented

---

## Deployment Execution

### Step 1: Prepare Deployment Environment
```bash
# SSH into your production server
ssh user@your-domain.com

# Create deployment directory
mkdir -p /opt/placement-management
cd /opt/placement-management

# Clone the repository
git clone https://github.com/piyush5046/placement-management.git
cd placement-management
```
- [ ] Connected to production server
- [ ] Deployment directory created
- [ ] Repository cloned

### Step 2: Configure Environment
```bash
# Copy and edit environment file
cp .env.production.example .env.production
nano .env.production

# Update the following:
# - DB_PASSWORD
# - JWT_SECRET
# - BACKEND_API_URL
# - FRONTEND_URL
# - Other credentials
```
- [ ] .env.production configured
- [ ] All required variables set
- [ ] Sensitive data secured

### Step 3: Build Docker Images
```bash
# Make script executable
chmod +x deploy-production.sh

# Build images (or let script handle it)
docker build -t placement-backend:1.0.0 ./backend/placement-management-backend/
docker build -t placement-frontend:1.0.0 ./frontend/
```
- [ ] Backend image built successfully
- [ ] Frontend image built successfully
- [ ] Images tagged correctly

### Step 4: Deploy to Production
```bash
# Run the automated deployment script
./deploy-production.sh

# Or manually with docker-compose
docker-compose -f docker-compose.production.yml up -d
```
- [ ] Docker Compose started
- [ ] MySQL container running
- [ ] Backend container running
- [ ] Frontend container running

### Step 5: Verify Deployment
```bash
# Check container status
docker ps

# Check logs
docker-compose -f docker-compose.production.yml logs -f

# Test API health
curl http://localhost:8080/api/health

# Test frontend
curl http://localhost/
```
- [ ] All containers running
- [ ] No critical errors in logs
- [ ] API health check passed
- [ ] Frontend loads successfully

### Step 6: Configure SSL/TLS
```bash
# If using Let's Encrypt
sudo certbot certonly --standalone -d your-domain.com -d api.your-domain.com

# Update nginx configuration
sudo nano /etc/nginx/sites-available/placement
```
- [ ] SSL certificate installed
- [ ] HTTPS working on frontend
- [ ] HTTPS working on API
- [ ] SSL certificate auto-renewal configured

### Step 7: Configure Reverse Proxy
```bash
# Update Nginx configuration
sudo nano /etc/nginx/nginx.conf

# Test configuration
sudo nginx -t

# Reload Nginx
sudo systemctl reload nginx
```
- [ ] Reverse proxy configured
- [ ] Traffic routed correctly
- [ ] HTTPS enforced
- [ ] Headers configured

### Step 8: Database Initialization
```bash
# Check if database is initialized
docker-compose -f docker-compose.production.yml exec mysql mysql -u root -p -e "USE placement_management; SHOW TABLES;"

# If needed, run migrations
docker-compose -f docker-compose.production.yml exec backend java -jar app.jar --spring.jpa.hibernate.ddl-auto=update
```
- [ ] Database tables created
- [ ] Initial data loaded
- [ ] Migrations completed
- [ ] Database validated

### Step 9: Set Up Monitoring & Logging
```bash
# Configure logging
mkdir -p /var/log/placement-management
chown docker:docker /var/log/placement-management

# View logs
docker-compose -f docker-compose.production.yml logs -f backend
docker-compose -f docker-compose.production.yml logs -f frontend
```
- [ ] Logging directory created
- [ ] Logs accessible
- [ ] Log rotation configured
- [ ] Monitoring tools installed

### Step 10: Configure Backups
```bash
# Create backup script
nano /usr/local/bin/backup-placement.sh

# Make executable
chmod +x /usr/local/bin/backup-placement.sh

# Add to crontab
crontab -e
# Add: 0 2 * * * /usr/local/bin/backup-placement.sh
```
- [ ] Backup script created
- [ ] Backup tested
- [ ] Cron job scheduled
- [ ] Backup storage location confirmed

---

## Post-Deployment Verification

### Functional Testing
- [ ] Login with test credentials works
- [ ] Dashboard loads correctly
- [ ] Can create a job posting
- [ ] Can submit an application
- [ ] Can update application status
- [ ] Admin features accessible
- [ ] Reports generate correctly
- [ ] Audit logs record events

### Performance Testing
- [ ] Frontend loads in < 2 seconds
- [ ] API responds in < 200ms
- [ ] Database queries optimized
- [ ] No memory leaks observed
- [ ] CPU usage under control

### Security Testing
- [ ] HTTPS enforced
- [ ] SQL injection prevention working
- [ ] XSS protection active
- [ ] CORS configured correctly
- [ ] Authentication working
- [ ] Authorization enforced
- [ ] Audit logs recording

### Integration Testing
- [ ] Frontend ↔ Backend communication
- [ ] Backend ↔ Database communication
- [ ] Email notifications (if configured)
- [ ] File uploads working
- [ ] Session management working

---

## Production Deployment Sign-Off

- [ ] All checklist items completed
- [ ] Application tested thoroughly
- [ ] Performance benchmarks met
- [ ] Security validation passed
- [ ] Team has been notified
- [ ] Monitoring is active
- [ ] Rollback plan ready
- [ ] Documentation updated

**Deployment Date**: ___________
**Deployed By**: ___________
**Approved By**: ___________

---

## Rollback Procedure (If Needed)

```bash
# 1. Stop current containers
docker-compose -f docker-compose.production.yml down

# 2. Restore database backup
docker exec placement_mysql_prod mysql -u root -p < backup_YYYYMMDD_HHMMSS.sql

# 3. Revert to previous image
docker-compose -f docker-compose.production.yml pull  # Get previous version
docker-compose -f docker-compose.production.yml up -d

# 4. Verify services
docker ps
curl http://localhost:8080/api/health
```

**Rollback completed at**: ___________

---

## Support & Documentation

- **README**: Complete project documentation
- **DEPLOYMENT_GUIDE.md**: Detailed deployment instructions
- **CI_CD_GUIDE.md**: CI/CD pipeline information
- **ARCHITECTURE.md**: System architecture details
- **GitHub Issues**: Report problems
- **GitHub Discussions**: Ask questions

---

**Successfully deployed on**: ___________
**Application Version**: 1.0.0
**Status**: ✅ Production Ready
