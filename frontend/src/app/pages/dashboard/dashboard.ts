import { Component, inject, OnInit } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink],
  templateUrl: './dashboard.html',
})
export class Dashboard implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  ngOnInit(): void {
    // Redirect admins to admin dashboard
    if (this.authService.isAdmin()) {
      this.router.navigate(['/admin-dashboard']);
    }
  }

  logout(): void {
    this.authService.logout();
  }
}
