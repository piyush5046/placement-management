import { Component, OnInit, inject } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { timeout } from 'rxjs';
import { AuthService } from '../../services/auth.service';
import { StudentService, Student } from '../../services/student.service';

@Component({
  selector: 'app-profile',
  imports: [CommonModule, FormsModule],
  templateUrl: './profile.html',
  styleUrl: './profile.css',
})
export class Profile implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly studentService = inject(StudentService);
  private readonly router = inject(Router);

  isLoading = true;
  isSaving = false;
  isEditing = false;
  errorMessage = '';
  successMessage = '';
  studentId = '';

  profile = {
    name: '',
    email: '',
    phone: '',
    qualification: '',
    address: '',
  };

  originalProfile = { ...this.profile };

  ngOnInit(): void {
    this.studentId = localStorage.getItem('placement_student_id') || '';

    if (!this.studentId) {
      this.errorMessage = 'Student profile not found. Please log in again.';
      this.isLoading = false;
      return;
    }

    this.loadProfile();
  }

  loadProfile(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.studentService
      .getStudentById(Number(this.studentId))
      .pipe(timeout(10000))
      .subscribe({
        next: (student) => {
          this.profile = {
            name: student.name || '',
            email: student.user?.email || '',
            phone: student.phone || '',
            qualification: student.qualification || '',
            address: student.address || '',
          };
          this.originalProfile = { ...this.profile };
          this.isLoading = false;
        },
        error: (error) => {
          console.error('Error loading profile:', error);
          this.errorMessage = 'Unable to load profile. Please try again.';
          this.isLoading = false;
        },
      });
  }

  enableEdit(): void {
    this.isEditing = true;
    this.errorMessage = '';
    this.successMessage = '';
  }

  cancelEdit(): void {
    this.profile = { ...this.originalProfile };
    this.isEditing = false;
    this.errorMessage = '';
    this.successMessage = '';
  }

  saveProfile(): void {
    if (!this.validateForm()) {
      this.errorMessage = 'Please fill in all required fields correctly.';
      return;
    }

    this.isSaving = true;
    this.errorMessage = '';
    this.successMessage = '';

    const updateData = {
      name: this.profile.name,
      phone: this.profile.phone,
      qualification: this.profile.qualification,
      address: this.profile.address,
    };

    this.studentService
      .updateStudent(Number(this.studentId), updateData)
      .pipe(timeout(10000))
      .subscribe({
        next: () => {
          this.originalProfile = { ...this.profile };
          this.isSaving = false;
          this.isEditing = false;
          this.successMessage = 'Profile updated successfully!';
          setTimeout(() => {
            this.successMessage = '';
          }, 3000);
        },
        error: (error) => {
          console.error('Error updating profile:', error);
          this.isSaving = false;
          this.errorMessage = 'Failed to update profile. Please try again.';
        },
      });
  }

  private validateForm(): boolean {
    const { name, phone, qualification, address } = this.profile;

    if (!name || !name.trim()) {
      return false;
    }

    if (phone && !/^\d{10}$|^\+\d{1,3}[-.\s]?\d{1,14}$/.test(phone.replace(/[\s.-]/g, ''))) {
      return false;
    }

    if (!qualification || !qualification.trim()) {
      return false;
    }

    if (!address || !address.trim()) {
      return false;
    }

    return true;
  }

  logout(): void {
    this.authService.logout();
  }
}
