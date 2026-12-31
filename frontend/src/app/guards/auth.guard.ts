import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';

export const authGuard: CanActivateFn = () => {
  const router = inject(Router);

  if (localStorage.getItem('placement_jwt')) {
    return true;
  }

  return router.createUrlTree(['/login']);
};
