import { Injectable, inject } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { filter } from 'rxjs/operators';
import { AuditService } from '../services/audit.service';

@Injectable({
  providedIn: 'root',
})
export class RouteAuditInterceptor {
  private router = inject(Router);
  private auditService = inject(AuditService);
  private previousRoute = '';

  constructor() {
    this.initializeRouteTracking();
  }

  private initializeRouteTracking(): void {
    this.router.events
      .pipe(filter((event) => event instanceof NavigationEnd))
      .subscribe((event: any) => {
        const currentRoute = event.urlAfterRedirects || event.url;

        if (currentRoute !== this.previousRoute) {
          this.previousRoute = currentRoute;

          const isAuthenticated = !!localStorage.getItem('placement_user_id');

          if (isAuthenticated && currentRoute !== '/login' && currentRoute !== '/register') {
            this.auditService.logRoute(currentRoute).subscribe({
              error: (err) => {
                console.warn('Failed to log route:', err);
              },
            });
          }
        }
      });
  }
}
