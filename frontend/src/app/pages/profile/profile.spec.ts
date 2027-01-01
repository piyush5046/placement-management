import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { AuthService } from '../../services/auth.service';
import { StudentService } from '../../services/student.service';
import { Profile } from './profile';

describe('Profile', () => {
  afterEach(() => {
    localStorage.removeItem('placement_student_id');
  });

  it('loads and saves profile fields using the student service', async () => {
    const student = {
      id: 7,
      name: 'Student',
      email: 'student@example.com',
      phone: '1234567890',
      qualification: 'B.Tech',
      address: 'Address',
    };
    const studentService = {
      getById: vi.fn().mockReturnValue(of(student)),
      update: vi.fn().mockReturnValue(of(student)),
    };
    localStorage.setItem('placement_student_id', '7');

    await TestBed.configureTestingModule({
      imports: [Profile],
      providers: [
        { provide: StudentService, useValue: studentService },
        { provide: AuthService, useValue: { logout: vi.fn() } },
      ],
    }).compileComponents();

    const fixture = TestBed.createComponent(Profile);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(studentService.getById).toHaveBeenCalledWith(7);
    expect(fixture.nativeElement.querySelector('#email').value).toBe(student.email);

    fixture.nativeElement.querySelector('.btn-primary').click();
    fixture.detectChanges();
    const name = fixture.nativeElement.querySelector('#name') as HTMLInputElement;
    name.value = 'Updated Student';
    name.dispatchEvent(new Event('input'));
    fixture.nativeElement.querySelector('.btn-success').click();

    expect(studentService.update).toHaveBeenCalledWith(7, {
      name: 'Updated Student',
      email: student.email,
      phone: student.phone,
      qualification: student.qualification,
      address: student.address,
    });
    expect(fixture.componentInstance.successMessage).toBe('Profile updated successfully!');
  });
});
