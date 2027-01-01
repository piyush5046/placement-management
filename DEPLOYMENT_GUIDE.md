# 🚀 Deployment Guide

Complete guide for deploying the Placement Management System to production environments.

---

## Table of Contents

1. [Deployment Options](#deployment-options)
2. [Prerequisites](#prerequisites)
3. [Environment Setup](#environment-setup)
4. [Docker Deployment](#docker-deployment)
5. [Kubernetes Deployment](#kubernetes-deployment)
6. [Manual Deployment](#manual-deployment)
7. [Database Migration](#database-migration)
8. [Monitoring & Logging](#monitoring--logging)
9. [Rollback Procedures](#rollback-procedures)
10. [Security Considerations](#security-considerations)

---

## Deployment Options

### Option 1: Docker Compose (Recommended for Development)
- Easy local testing
- All services in containers
- No local installation required

### Option 2: Kubernetes (Production)
- Scalable and resilient
- Auto-healing and load balancing
- Best for high-traffic scenarios

### Option 3: Manual Deployment (Custom Infrastructure)
- Traditional server setup
- Full control over environment
- Suitable for on-premise deployments

---

## Prerequisites

### For All Deployments
- Docker & Docker Compose (for containerized deployments)
- Git for source control
- SSH access to deployment servers
- Valid SSL certificates (for HTTPS)

### For Kubernetes
- Kubernetes cluster (1.20+)
- kubectl CLI tool
- Helm package manager (optional)

### For Manual Deployment
- Linux/Ubuntu server (18.04+)
- Java 17 JDK
- Node.js 18+
- MySQL 8.0+
- Nginx or Apache web server

---

## Environment Setup

### Create Environment Files

#### `.env` file for Docker
```properties
# Database
DB_HOST=mysql
DB_PORT=3306
DB_NAME=placement_management
DB_USER=root
DB_PASSWORD=secure_password_here

# Backend
JAVA_OPTS=-Xmx1024m -Xms512m
JWT_SECRET=your-very-secure-jwt-secret-key-here
JWT_EXPIRATION=86400000

# Frontend
BACKEND_URL=http://localhost:8080/api
ENVIRONMENT=production

# Redis (optional caching)
REDIS_HOST=redis
REDIS_PORT=6379
```

#### `backend/.env.production` for Production
```properties
spring.datasource.url=jdbc:mysql://${DB_HOST}:${DB_PORT}/${DB_NAME}
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

server.port=8080
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=${SSL_PASSWORD}

jwt.secret=${JWT_SECRET}
jwt.expiration=${JWT_EXPIRATION}

logging.level.root=WARN
logging.level.com.example.placement=INFO
```

---

## Updating Existing Production Databases

Production runs Hibernate with `ddl-auto=validate`, so apply the notification
schema before deploying this release. From the repository root, run:

```bash
mysql --host=<db-host> --user=<db-user> --password <database-name> \
  < backend/placement-management-backend/src/main/resources/db/manual/V21__notifications.sql
```

The script creates the notification table, recipient index, and user foreign
key. It is safe to run again if the table already exists.

---

## Docker Deployment

### Step 1: Create Dockerfile

#### Backend Dockerfile
```dockerfile
FROM maven:3.8.4-openjdk-17 as builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=builder /app/target/placement-management-backend-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### Frontend Dockerfile
```dockerfile
FROM node:18-alpine as builder
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN ng build --prod

FROM nginx:alpine
COPY --from=builder /app/dist/placement-frontend /usr/share/nginx/html
COPY nginx.conf /etc/nginx/nginx.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

### Step 2: Create docker-compose.yml

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: placement_mysql
    environment:
      MYSQL_ROOT_PASSWORD: ${DB_PASSWORD}
      MYSQL_DATABASE: ${DB_NAME}
    volumes:
      - mysql_data:/var/lib/mysql
    ports:
      - "3306:3306"
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      timeout: 20s
      retries: 10

  backend:
    build: ./backend/placement-management-backend
    container_name: placement_backend
    depends_on:
      mysql:
        condition: service_healthy
    environment:
      DB_HOST: mysql
      DB_PORT: 3306
      DB_NAME: ${DB_NAME}
      DB_USER: ${DB_USER}
      DB_PASSWORD: ${DB_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      JWT_EXPIRATION: ${JWT_EXPIRATION}
    ports:
      - "8080:8080"
    volumes:
      - backend_logs:/app/logs

  frontend:
    build: ./frontend
    container_name: placement_frontend
    depends_on:
      - backend
    environment:
      BACKEND_URL: http://backend:8080/api
    ports:
      - "80:80"
    volumes:
      - frontend_logs:/var/log/nginx

volumes:
  mysql_data:
  backend_logs:
  frontend_logs:
```

### Step 3: Deploy with Docker Compose

```bash
# Build images
docker-compose build

# Start services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down

# Stop and remove volumes
docker-compose down -v
```

---

## Kubernetes Deployment

### Step 1: Create Kubernetes Manifests

#### ConfigMap for Configuration
```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: placement-config
spec:
  application.properties: |
    spring.datasource.url=jdbc:mysql://mysql-service:3306/placement_management
    spring.datasource.username=root
    spring.datasource.password=secure_password
    spring.jpa.hibernate.ddl-auto=validate
    server.port=8080
    jwt.secret=your-jwt-secret
    jwt.expiration=86400000
```

#### MySQL Deployment
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: mysql-deployment
spec:
  replicas: 1
  selector:
    matchLabels:
      app: mysql
  template:
    metadata:
      labels:
        app: mysql
    spec:
      containers:
      - name: mysql
        image: mysql:8.0
        ports:
        - containerPort: 3306
        env:
        - name: MYSQL_ROOT_PASSWORD
          valueFrom:
            secretKeyRef:
              name: mysql-secret
              key: root-password
        - name: MYSQL_DATABASE
          value: placement_management
        volumeMounts:
        - name: mysql-storage
          mountPath: /var/lib/mysql
      volumes:
      - name: mysql-storage
        persistentVolumeClaim:
          claimName: mysql-pvc
---
apiVersion: v1
kind: Service
metadata:
  name: mysql-service
spec:
  type: ClusterIP
  ports:
  - port: 3306
    targetPort: 3306
  selector:
    app: mysql
```

#### Backend Deployment
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: backend-deployment
spec:
  replicas: 3
  selector:
    matchLabels:
      app: backend
  template:
    metadata:
      labels:
        app: backend
    spec:
      containers:
      - name: backend
        image: placement-backend:latest
        ports:
        - containerPort: 8080
        env:
        - name: DB_HOST
          value: mysql-service
        - name: DB_PORT
          value: "3306"
        - name: DB_NAME
          value: placement_management
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /api/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /api/health
            port: 8080
          initialDelaySeconds: 5
          periodSeconds: 5
---
apiVersion: v1
kind: Service
metadata:
  name: backend-service
spec:
  type: LoadBalancer
  ports:
  - port: 8080
    targetPort: 8080
  selector:
    app: backend
```

#### Frontend Deployment
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: frontend-deployment
spec:
  replicas: 3
  selector:
    matchLabels:
      app: frontend
  template:
    metadata:
      labels:
        app: frontend
    spec:
      containers:
      - name: frontend
        image: placement-frontend:latest
        ports:
        - containerPort: 80
        resources:
          requests:
            memory: "256Mi"
            cpu: "100m"
          limits:
            memory: "512Mi"
            cpu: "250m"
        livenessProbe:
          httpGet:
            path: /
            port: 80
          initialDelaySeconds: 10
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /
            port: 80
          initialDelaySeconds: 5
          periodSeconds: 5
---
apiVersion: v1
kind: Service
metadata:
  name: frontend-service
spec:
  type: LoadBalancer
  ports:
  - port: 80
    targetPort: 80
  selector:
    app: frontend
```

### Step 2: Deploy to Kubernetes

```bash
# Create namespace
kubectl create namespace placement

# Create secrets
kubectl create secret generic mysql-secret \
  --from-literal=root-password=secure_password \
  -n placement

# Apply manifests
kubectl apply -f mysql-deployment.yaml -n placement
kubectl apply -f backend-deployment.yaml -n placement
kubectl apply -f frontend-deployment.yaml -n placement

# Verify deployment
kubectl get pods -n placement
kubectl get services -n placement

# View logs
kubectl logs -n placement deployment/backend-deployment
kubectl logs -n placement deployment/frontend-deployment

# Scale replicas
kubectl scale deployment backend-deployment --replicas=5 -n placement
```

---

## Manual Deployment

### Step 1: Server Setup

```bash
# Update system
sudo apt-get update
sudo apt-get upgrade -y

# Install Java 17
sudo apt-get install -y openjdk-17-jdk
java -version

# Install Node.js
curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
sudo apt-get install -y nodejs
node --version

# Install MySQL
sudo apt-get install -y mysql-server
sudo mysql_secure_installation

# Install Nginx
sudo apt-get install -y nginx
sudo systemctl enable nginx
sudo systemctl start nginx
```

### Step 2: Clone Repository

```bash
cd /opt
sudo git clone https://github.com/piyush5046/placement-management.git
sudo chown -R $USER:$USER placement-management
cd placement-management
```

### Step 3: Build Backend

```bash
cd backend/placement-management-backend

# Update application.properties
nano src/main/resources/application.properties

# Build
mvn clean package -DskipTests

# Create systemd service
sudo nano /etc/systemd/system/placement-backend.service
```

#### Backend Service File
```ini
[Unit]
Description=Placement Management Backend
After=network.target mysql.service

[Service]
Type=simple
User=ubuntu
WorkingDirectory=/opt/placement-management/backend/placement-management-backend
ExecStart=/usr/bin/java -jar target/placement-management-backend-0.0.1-SNAPSHOT.jar
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

```bash
# Enable and start service
sudo systemctl daemon-reload
sudo systemctl enable placement-backend.service
sudo systemctl start placement-backend.service
sudo systemctl status placement-backend.service
```

### Step 4: Build Frontend

```bash
cd frontend

# Install dependencies
npm install --production

# Build
ng build --prod

# Copy to Nginx
sudo cp -r dist/placement-frontend/* /var/www/html/
sudo chown -R www-data:www-data /var/www/html/
```

#### Nginx Configuration
```nginx
server {
    listen 80;
    server_name your-domain.com;

    root /var/www/html;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://localhost:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    error_page 404 /index.html;
}
```

```bash
# Enable site
sudo ln -s /etc/nginx/sites-available/placement /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx
```

### Step 5: SSL Certificate

```bash
# Using Let's Encrypt
sudo apt-get install -y certbot python3-certbot-nginx

# Obtain certificate
sudo certbot certonly --nginx -d your-domain.com

# Update Nginx configuration for HTTPS
# (Auto-configured by certbot)

# Test renewal
sudo certbot renew --dry-run

# Enable auto-renewal
sudo systemctl enable certbot.timer
```

---

## Database Migration

### Backup Production Database

```bash
# Backup
mysqldump -u root -p placement_management > backup_$(date +%Y%m%d_%H%M%S).sql

# Restore
mysql -u root -p placement_management < backup_20240101_120000.sql
```

### Update Database Schema

```bash
# Update Hibernate DDL mode to 'validate' in production
spring.jpa.hibernate.ddl-auto=validate

# For schema changes, use Flyway or Liquibase migrations
# (Create migration scripts in src/main/resources/db/migration/)
```

---

## Monitoring & Logging

### Application Logs

```bash
# Backend logs
sudo journalctl -u placement-backend.service -f

# Frontend logs
tail -f /var/log/nginx/access.log
tail -f /var/log/nginx/error.log
```

### Health Checks

```bash
# Backend health
curl http://localhost:8080/api/health

# Database connection
curl http://localhost:8080/api/db/health
```

### Monitoring Tools

- **Prometheus**: Metrics collection
- **Grafana**: Visualization
- **ELK Stack**: Log aggregation
- **DataDog/New Relic**: APM solutions

---

## Rollback Procedures

### Docker Rollback

```bash
# Revert to previous image version
docker-compose pull --no-parallel
docker-compose up -d --no-deps backend

# Or restore from backup
docker restore backup_container_id
```

### Kubernetes Rollback

```bash
# View revision history
kubectl rollout history deployment/backend-deployment -n placement

# Rollback to previous revision
kubectl rollout undo deployment/backend-deployment -n placement

# Rollback to specific revision
kubectl rollout undo deployment/backend-deployment --to-revision=2 -n placement
```

### Manual Server Rollback

```bash
# Restore previous JAR
cd /opt/placement-management/backend/placement-management-backend
sudo systemctl stop placement-backend.service
sudo cp target/placement-management-backend-0.0.1-SNAPSHOT.jar.backup target/placement-management-backend-0.0.1-SNAPSHOT.jar
sudo systemctl start placement-backend.service

# Restore database
mysql -u root -p placement_management < backup_previous_version.sql
```

---

## Security Considerations

### Best Practices

1. **Environment Variables**
   - Never commit secrets to Git
   - Use `.env` files with .gitignore
   - Rotate keys regularly

2. **SSL/TLS**
   - Use HTTPS in production
   - Use Let's Encrypt for certificates
   - Enable HSTS headers

3. **Database Security**
   - Use strong passwords
   - Restrict network access
   - Enable encryption at rest
   - Regular backups

4. **API Security**
   - Use JWT with short expiration
   - Implement rate limiting
   - Use CORS securely
   - Validate all inputs

5. **Infrastructure**
   - Use firewall rules
   - SSH key-based authentication
   - Regular security updates
   - Monitor access logs

### Security Headers

```nginx
# In Nginx configuration
add_header X-Frame-Options "SAMEORIGIN" always;
add_header X-Content-Type-Options "nosniff" always;
add_header X-XSS-Protection "1; mode=block" always;
add_header Referrer-Policy "no-referrer-when-downgrade" always;
add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;
```

---

## Troubleshooting Deployment

### Common Issues

#### Backend not connecting to database
```bash
# Check MySQL connection
mysql -h localhost -u root -p
SHOW DATABASES;

# Check backend logs
sudo journalctl -u placement-backend.service -n 50
```

#### Frontend not loading
```bash
# Check Nginx configuration
sudo nginx -t

# Check frontend files
ls -la /var/www/html/

# Check browser console for errors
```

#### Port conflicts
```bash
# Find process using port
sudo lsof -i :8080
sudo lsof -i :80

# Kill process
sudo kill -9 <PID>
```

#### Certificate issues
```bash
# Check certificate
sudo certbot certificates

# Renew certificate
sudo certbot renew --force-renewal
```

---

## Support

For deployment issues, please:
1. Check logs and error messages
2. Verify all prerequisites
3. Review security configurations
4. Check GitHub Issues
5. Contact support team

---

**Last Updated**: January 1, 2027
**Version**: 1.0
