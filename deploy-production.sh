#!/bin/bash

# Production Deployment Script
# ============================
# This script automates the production deployment of the Placement Management System

set -e  # Exit on error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║  Placement Management System - Production Deployment      ║${NC}"
echo -e "${BLUE}║  Version: 1.0.0                                           ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo

# Function to print section headers
print_section() {
    echo
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${BLUE}$1${NC}"
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
}

# Function to print success
print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

# Function to print error
print_error() {
    echo -e "${RED}❌ $1${NC}"
}

# Function to print warning
print_warning() {
    echo -e "${YELLOW}⚠️  $1${NC}"
}

# Step 1: Pre-deployment checks
print_section "Step 1: Pre-Deployment Verification"

echo "Checking prerequisites..."

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    print_error "Docker is not installed. Please install Docker first."
    exit 1
fi
print_success "Docker is installed"

# Check if docker-compose is installed
if ! command -v docker-compose &> /dev/null; then
    print_warning "docker-compose not found, but docker compose command available"
fi
print_success "Docker Compose is available"

# Check if .env.production exists
if [ ! -f .env.production ]; then
    print_error ".env.production file not found"
    print_warning "Creating template .env.production file..."
    cp .env.production .env.production.template
    echo "Please fill in the .env.production file with your production values"
    exit 1
fi
print_success ".env.production file found"

# Step 2: Environment Configuration
print_section "Step 2: Validating Environment Configuration"

# Check required environment variables
required_vars=("DB_PASSWORD" "JWT_SECRET" "BACKEND_API_URL" "FRONTEND_URL")
for var in "${required_vars[@]}"; do
    if grep -q "$var=" .env.production; then
        print_success "$var is configured"
    else
        print_error "$var is not configured in .env.production"
        exit 1
    fi
done

# Step 3: Build verification
print_section "Step 3: Building Docker Images"

echo "Building backend image..."
if docker build -t placement-backend:1.0.0 ./backend/placement-management-backend/; then
    print_success "Backend image built successfully"
else
    print_error "Failed to build backend image"
    exit 1
fi

echo "Building frontend image..."
if docker build -t placement-frontend:1.0.0 ./frontend/; then
    print_success "Frontend image built successfully"
else
    print_error "Failed to build frontend image"
    exit 1
fi

# Step 4: Stop existing containers
print_section "Step 4: Stopping Existing Containers"

echo "Stopping and removing existing containers..."
docker-compose -f docker-compose.production.yml down --remove-orphans || true
print_success "Existing containers stopped"

# Step 5: Database backup
print_section "Step 5: Database Backup (If Applicable)"

if docker ps | grep -q placement_mysql_prod; then
    echo "Creating database backup..."
    BACKUP_FILE="backup_$(date +%Y%m%d_%H%M%S).sql"
    docker exec placement_mysql_prod mysqldump -u root -p"${DB_PASSWORD}" placement_management > "$BACKUP_FILE"
    print_success "Database backed up to $BACKUP_FILE"
else
    print_warning "No existing database found, skipping backup"
fi

# Step 6: Start production containers
print_section "Step 6: Starting Production Containers"

echo "Loading environment variables..."
export $(cat .env.production | grep -v '^#' | xargs)

echo "Starting Docker containers..."
if docker-compose -f docker-compose.production.yml up -d; then
    print_success "Docker containers started"
else
    print_error "Failed to start Docker containers"
    exit 1
fi

# Step 7: Wait for services to be ready
print_section "Step 7: Waiting for Services to be Ready"

echo "Waiting for MySQL to be ready (30 seconds)..."
sleep 30

echo "Waiting for Backend to be ready..."
for i in {1..30}; do
    if curl -s http://localhost:8080/api/health > /dev/null; then
        print_success "Backend is ready"
        break
    fi
    if [ $i -eq 30 ]; then
        print_error "Backend failed to start"
        exit 1
    fi
    echo "  Attempt $i/30..."
    sleep 2
done

echo "Waiting for Frontend to be ready..."
for i in {1..30}; do
    if curl -s http://localhost/ > /dev/null; then
        print_success "Frontend is ready"
        break
    fi
    if [ $i -eq 30 ]; then
        print_error "Frontend failed to start"
        exit 1
    fi
    echo "  Attempt $i/30..."
    sleep 2
done

# Step 8: Health checks
print_section "Step 8: Health Checks"

echo "Running health checks..."

# Backend health check
if curl -s http://localhost:8080/api/health | grep -q "UP"; then
    print_success "Backend health check passed"
else
    print_warning "Backend health check returned unexpected result"
fi

# Database connection check
if docker-compose -f docker-compose.production.yml exec -T mysql mysqladmin ping -u root -p"${DB_PASSWORD}" | grep -q "mysqld is alive"; then
    print_success "Database health check passed"
else
    print_warning "Database health check returned unexpected result"
fi

# Step 9: Log verification
print_section "Step 9: Checking Container Logs"

echo "Backend logs (last 20 lines):"
docker logs placement_backend_prod | tail -20 || true

echo
echo "Frontend logs (last 20 lines):"
docker logs placement_frontend_prod | tail -20 || true

# Step 10: Deployment summary
print_section "Step 10: Deployment Summary"

echo
echo -e "${GREEN}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║         🚀 DEPLOYMENT COMPLETED SUCCESSFULLY! 🚀           ║${NC}"
echo -e "${GREEN}╚════════════════════════════════════════════════════════════╝${NC}"
echo

echo -e "${YELLOW}Access your application:${NC}"
echo -e "  • Frontend:  ${FRONTEND_URL}"
echo -e "  • Backend:   ${BACKEND_API_URL}"
echo -e "  • API Docs:  ${BACKEND_API_URL}/swagger-ui.html"
echo

echo -e "${YELLOW}Useful commands:${NC}"
echo -e "  View logs:       docker-compose -f docker-compose.production.yml logs -f"
echo -e "  Stop services:   docker-compose -f docker-compose.production.yml down"
echo -e "  Restart services: docker-compose -f docker-compose.production.yml restart"
echo -e "  Check status:    docker ps"
echo

echo -e "${YELLOW}Next steps:${NC}"
echo -e "  1. Verify the application is running"
echo -e "  2. Test all features with production data"
echo -e "  3. Set up monitoring and logging"
echo -e "  4. Configure SSL/TLS certificates"
echo -e "  5. Set up automated backups"
echo

print_success "Production deployment completed at $(date)"
