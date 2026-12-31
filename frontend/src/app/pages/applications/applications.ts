import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { timeout } from 'rxjs';
import { ApplicationService, JobApplication } from '../../services/application.service';

@Component({
  selector: 'app-applications',
  imports: [RouterLink],
  templateUrl: './applications.html',
  styleUrl: './applications.css',
})
export class Applications implements OnInit {
  private readonly applicationService = inject(ApplicationService);

  applications: JobApplication[] = [];
  isLoading = true;
  errorMessage = '';

  ngOnInit(): void {
    const studentId = Number(localStorage.getItem('placement_student_id'));

    if (!studentId) {
      this.errorMessage = 'Student profile not found. Please log in again.';
      this.isLoading = false;
      return;
    }

    this.applicationService.getByStudent(studentId).pipe(timeout(10000)).subscribe({
      next: applications => {
        this.applications = applications;
        this.isLoading = false;
      },
      error: () => {
        this.errorMessage = 'Unable to load your applications.';
        this.isLoading = false;
      },
    });
  }
}
