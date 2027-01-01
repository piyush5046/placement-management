import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit, inject } from '@angular/core';
import { NavigationEnd, Router } from '@angular/router';
import { Subscription, filter } from 'rxjs';
import { AuthService } from '../../services/auth.service';
import { NotificationService, UserNotification } from '../../services/notification.service';

@Component({
  selector: 'app-notification-center',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './notification-center.html',
  styleUrl: './notification-center.css',
})
export class NotificationCenter implements OnInit, OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly notificationService = inject(NotificationService);
  private readonly router = inject(Router);
  private routeSubscription?: Subscription;

  isVisible = false;
  isOpen = false;
  actionError = '';
  readonly notifications$ = this.notificationService.notifications$;
  readonly unreadCount$ = this.notificationService.unreadCount$;
  readonly error$ = this.notificationService.error$;

  ngOnInit(): void {
    this.syncSession();
    this.routeSubscription = this.router.events
      .pipe(filter((event): event is NavigationEnd => event instanceof NavigationEnd))
      .subscribe(() => this.syncSession());
  }

  ngOnDestroy(): void {
    this.routeSubscription?.unsubscribe();
    this.notificationService.stop();
  }

  toggle(): void {
    this.isOpen = !this.isOpen;
    this.actionError = '';
  }

  openNotification(notification: UserNotification): void {
    const navigate = () => {
      this.isOpen = false;
      if (notification.link) {
        void this.router.navigateByUrl(notification.link);
      }
    };

    if (notification.read) {
      navigate();
      return;
    }

    this.notificationService.markRead(notification.id).subscribe({
      next: navigate,
      error: error => {
        console.error('Unable to mark notification as read:', error);
        this.actionError = 'Could not mark this notification as read.';
      },
    });
  }

  private syncSession(): void {
    const token = this.authService.getToken();
    const isPublicRoute = this.router.url.startsWith('/login')
      || this.router.url.startsWith('/register');
    this.isVisible = !!token && !isPublicRoute;
    if (this.isVisible && token) {
      this.notificationService.start(token);
    } else {
      this.isOpen = false;
      this.notificationService.stop();
    }
  }
}
