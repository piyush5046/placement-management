import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { AuditService, AuditLog, AuditLogPage } from '../../services/audit.service';

@Component({
  selector: 'app-audit-logs',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './audit-logs.html',
  styleUrl: './audit-logs.css',
})
export class AuditLogsComponent implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly auditService = inject(AuditService);

  auditLogs: AuditLog[] = [];
  isLoading = false;
  errorMessage = '';
  userRole = '';

  // Pagination
  currentPage = 0;
  pageSize = 10;
  totalPages = 0;
  totalElements = 0;

  // Filters
  filterType = 'all'; // all, user, entity, action, dateRange
  selectedUserId = '';
  selectedEntityType = '';
  selectedAction = '';
  startDate = '';
  endDate = '';

  entityTypes = ['Student', 'Course', 'Job', 'Enrollment', 'JobApplication', 'Attendance', 'Assessment', 'Batch'];
  actions = ['CREATE', 'UPDATE', 'DELETE'];

  ngOnInit(): void {
    this.userRole = this.authService.getUserRole() || '';

    // Only admins can access audit logs
    if (!this.authService.isAdmin()) {
      this.errorMessage = 'Access denied. Only admins can view audit logs.';
      return;
    }

    this.loadAuditLogs();
  }

  loadAuditLogs(): void {
    this.isLoading = true;
    this.errorMessage = '';

    let request;

    switch (this.filterType) {
      case 'user':
        if (!this.selectedUserId) {
          this.errorMessage = 'Please select a user';
          this.isLoading = false;
          return;
        }
        request = this.auditService.getAuditLogsByUser(
          Number(this.selectedUserId),
          this.currentPage,
          this.pageSize
        );
        break;

      case 'entity':
        if (!this.selectedEntityType) {
          this.errorMessage = 'Please select an entity type';
          this.isLoading = false;
          return;
        }
        request = this.auditService.getAuditLogsByEntityType(
          this.selectedEntityType,
          this.currentPage,
          this.pageSize
        );
        break;

      case 'action':
        if (!this.selectedAction) {
          this.errorMessage = 'Please select an action';
          this.isLoading = false;
          return;
        }
        request = this.auditService.getAuditLogsByAction(
          this.selectedAction,
          this.currentPage,
          this.pageSize
        );
        break;

      case 'dateRange':
        if (!this.startDate || !this.endDate) {
          this.errorMessage = 'Please select both start and end dates';
          this.isLoading = false;
          return;
        }
        // Convert to ISO format with time
        const startDateTime = this.startDate + 'T00:00:00';
        const endDateTime = this.endDate + 'T23:59:59';
        request = this.auditService.getAuditLogsByDateRange(
          startDateTime,
          endDateTime,
          this.currentPage,
          this.pageSize
        );
        break;

      default: // all
        request = this.auditService.getAllAuditLogs(this.currentPage, this.pageSize);
        break;
    }

    request.subscribe({
      next: (data: AuditLogPage) => {
        this.auditLogs = data.content;
        this.totalPages = data.totalPages;
        this.totalElements = data.totalElements;
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Error loading audit logs:', error);
        this.errorMessage = 'Failed to load audit logs. ' + (error.error?.message || '');
        this.isLoading = false;
      },
    });
  }

  onFilterChange(): void {
    this.currentPage = 0;
    this.loadAuditLogs();
  }

  previousPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadAuditLogs();
    }
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.loadAuditLogs();
    }
  }

  goToPage(page: number): void {
    if (page >= 0 && page < this.totalPages) {
      this.currentPage = page;
      this.loadAuditLogs();
    }
  }

  exportToCSV(): void {
    if (this.auditLogs.length === 0) {
      this.errorMessage = 'No audit logs to export';
      return;
    }

    const headers = ['ID', 'User', 'Action', 'Entity Type', 'Entity ID', 'Timestamp', 'Description'];
    const rows = this.auditLogs.map((log) => [
      log.id,
      log.username,
      log.action,
      log.entityType,
      log.entityId,
      log.timestamp,
      log.description,
    ]);

    let csvContent = headers.join(',') + '\n';
    rows.forEach((row) => {
      csvContent += row.map((cell) => `"${cell}"`).join(',') + '\n';
    });

    const element = document.createElement('a');
    element.setAttribute('href', 'data:text/csv;charset=utf-8,' + encodeURIComponent(csvContent));
    element.setAttribute('download', `audit-logs-${new Date().toISOString()}.csv`);
    element.style.display = 'none';
    document.body.appendChild(element);
    element.click();
    document.body.removeChild(element);
  }

  getActionClass(action: string): string {
    switch (action) {
      case 'CREATE':
        return 'action-create';
      case 'UPDATE':
        return 'action-update';
      case 'DELETE':
        return 'action-delete';
      default:
        return 'action-unknown';
    }
  }

  viewDetails(log: AuditLog): void {
    // You can implement a modal to show details
    console.log('Log details:', log);
    alert(`
Action: ${log.action}
Entity: ${log.entityType} (ID: ${log.entityId})
User: ${log.username}
Timestamp: ${log.timestamp}
Description: ${log.description}

Old Value: ${log.oldValue || 'N/A'}
New Value: ${log.newValue || 'N/A'}
    `);
  }

  resetFilters(): void {
    this.filterType = 'all';
    this.selectedUserId = '';
    this.selectedEntityType = '';
    this.selectedAction = '';
    this.startDate = '';
    this.endDate = '';
    this.currentPage = 0;
    this.loadAuditLogs();
  }

  logout(): void {
    this.authService.logout();
  }
}
