import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApplicationService, JobApplication, StatusUpdate } from '../../services/application.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-applications-status',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './applications-status.html',
  styleUrl: './applications-status.css',
})
export class ApplicationsStatus implements OnInit {
  private readonly applicationService = inject(ApplicationService);
  private readonly router = inject(Router);

  applications: JobApplication[] = [];
  isLoading = true;
  errorMessage = '';
  successMessage = '';

  searchQuery = '';
  selectedStatus = '';
  selectedCompany = '';

  showModal = false;
  selectedApplication: JobApplication | null = null;
  newStatus: StatusUpdate = {
    status: 'APPLIED',
    comments: '',
  };

  statusOptions = [
    { value: 'APPLIED', label: 'Applied' },
    { value: 'UNDER_REVIEW', label: 'Under Review' },
    { value: 'SHORTLISTED', label: 'Shortlisted' },
    { value: 'REJECTED', label: 'Rejected' },
    { value: 'SELECTED', label: 'Selected' },
  ];

  ngOnInit(): void {
    this.checkAdminAccess();
    this.loadApplications();
  }

  private checkAdminAccess(): void {
    const role = localStorage.getItem('placement_user_role');
    if (role !== 'ADMIN') {
      this.router.navigate(['/dashboard']);
      return;
    }
  }

  private loadApplications(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.applicationService.getAllApplications().subscribe({
      next: (applications) => {
        this.applications = applications;
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Error loading applications:', error);
        this.errorMessage = 'Failed to load job applications.';
        this.isLoading = false;
      },
    });
  }

  get filteredApplications(): JobApplication[] {
    return this.applications.filter((app) => {
      const matchesSearch =
        !this.searchQuery ||
        app.student?.firstName?.toLowerCase().includes(this.searchQuery.toLowerCase()) ||
        app.student?.lastName?.toLowerCase().includes(this.searchQuery.toLowerCase()) ||
        app.student?.email?.toLowerCase().includes(this.searchQuery.toLowerCase()) ||
        app.job?.jobTitle?.toLowerCase().includes(this.searchQuery.toLowerCase());

      const matchesStatus = !this.selectedStatus || app.status === this.selectedStatus;

      const matchesCompany =
        !this.selectedCompany ||
        app.job?.companyName?.toLowerCase().includes(this.selectedCompany.toLowerCase());

      return matchesSearch && matchesStatus && matchesCompany;
    });
  }

  get companies(): string[] {
    const companies = new Set<string>();
    this.applications.forEach((app) => {
      if (app.job?.companyName) {
        companies.add(app.job.companyName);
      }
    });
    return Array.from(companies).sort();
  }

  openStatusModal(application: JobApplication): void {
    this.selectedApplication = application;
    this.newStatus = {
      status: (application.status as any) || 'APPLIED',
      comments: '',
    };
    this.showModal = true;
  }

  closeModal(): void {
    this.showModal = false;
    this.selectedApplication = null;
    this.newStatus = { status: 'APPLIED', comments: '' };
  }

  updateApplicationStatus(): void {
    if (!this.selectedApplication) {
      return;
    }

    this.applicationService.updateStatus(this.selectedApplication.id, this.newStatus).subscribe({
      next: (updated) => {
        const index = this.applications.findIndex((app) => app.id === updated.id);
        if (index !== -1) {
          this.applications[index] = updated;
        }
        this.successMessage = `Application status updated to ${this.newStatus.status}`;
        setTimeout(() => {
          this.successMessage = '';
        }, 3000);
        this.closeModal();
      },
      error: (error) => {
        console.error('Error updating application status:', error);
        this.errorMessage = 'Failed to update application status.';
      },
    });
  }

  getStatusBadgeClass(status: string): string {
    switch (status) {
      case 'APPLIED':
        return 'badge-blue';
      case 'UNDER_REVIEW':
        return 'badge-yellow';
      case 'SHORTLISTED':
        return 'badge-green';
      case 'SELECTED':
        return 'badge-success';
      case 'REJECTED':
        return 'badge-red';
      default:
        return 'badge-gray';
    }
  }

  getStatusDisplayName(status: string): string {
    const option = this.statusOptions.find((o) => o.value === status);
    return option ? option.label : status;
  }

  deleteApplication(id: number): void {
    if (confirm('Are you sure you want to delete this application?')) {
      this.applicationService.deleteApplication(id).subscribe({
        next: () => {
          this.applications = this.applications.filter((app) => app.id !== id);
          this.successMessage = 'Application deleted successfully';
          setTimeout(() => {
            this.successMessage = '';
          }, 3000);
        },
        error: (error) => {
          console.error('Error deleting application:', error);
          this.errorMessage = 'Failed to delete application.';
        },
      });
    }
  }
}
