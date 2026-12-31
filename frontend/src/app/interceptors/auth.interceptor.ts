import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError, timeout } from 'rxjs';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const router = inject(Router);
  const token = localStorage.getItem('placement_jwt');

  if (!token || request.url.includes('/api/auth/')) {
    return next(request).pipe(timeout(10000));
  }

  const authenticatedRequest = request.clone({
    setHeaders: {
      Authorization: `Bearer ${token}`,
    },
  });

  return next(authenticatedRequest).pipe(
    timeout(10000),
    catchError(error => {
      if (error instanceof HttpErrorResponse &&
          (error.status === 401 || error.status === 403)) {
        localStorage.removeItem('placement_jwt');
        localStorage.removeItem('placement_student_id');
        router.navigate(['/login']);
      }

      return throwError(() => error);
    }),
  );
};
