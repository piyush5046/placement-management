import { Component, inject, OnInit } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { RouteAuditInterceptor } from './interceptors/route-audit.interceptor';

@Component({
  imports: [RouterOutlet],
  selector: 'app-root',
  templateUrl: './app.html',
})
export class App implements OnInit {
  private routeAudit = inject(RouteAuditInterceptor);

  ngOnInit(): void {
    // RouteAuditInterceptor is automatically initialized via DI
  }
}
