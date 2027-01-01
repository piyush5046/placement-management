import { Router } from '@angular/router';
import { TestBed } from '@angular/core/testing';
import { EMPTY, of } from 'rxjs';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { NotificationCenter } from './notification-center';
import { AuthService } from '../../services/auth.service';
import { NotificationService } from '../../services/notification.service';

describe('NotificationCenter', () => {
  afterEach(() => {
    TestBed.resetTestingModule();
  });

  it('shows unread notifications and marks one read before navigating', async () => {
    const notification = {
      id: 8,
      type: 'APPLICATION_STATUS_CHANGED',
      title: 'Application status updated',
      message: 'Your application is now shortlisted.',
      link: '/applications',
      read: false,
      createdAt: '2027-01-02T00:00:00',
    };
    const notificationService = {
      notifications$: of([notification]),
      unreadCount$: of(1),
      error$: of(''),
      start: vi.fn(),
      stop: vi.fn(),
      markRead: vi.fn().mockReturnValue(of({ ...notification, read: true })),
    };
    const router = {
      url: '/dashboard',
      events: EMPTY,
      navigateByUrl: vi.fn(),
    };
    await TestBed.configureTestingModule({
      imports: [NotificationCenter],
      providers: [
        { provide: AuthService, useValue: { getToken: () => 'token' } },
        { provide: NotificationService, useValue: notificationService },
        { provide: Router, useValue: router },
      ],
    }).compileComponents();

    const fixture = TestBed.createComponent(NotificationCenter);
    fixture.detectChanges();
    fixture.nativeElement.querySelector('.notification-toggle').click();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('1');
    expect(fixture.nativeElement.textContent).toContain('Application status updated');
    fixture.nativeElement.querySelector('.notification-item').click();

    expect(notificationService.markRead).toHaveBeenCalledWith(8);
    expect(router.navigateByUrl).toHaveBeenCalledWith('/applications');
    fixture.destroy();
    expect(notificationService.stop).toHaveBeenCalled();
  });
});
