import { Routes } from '@angular/router';
import { Login } from './pages/login/login';
import { Dashboard } from './pages/dashboard/dashboard';
import { AdminDashboard } from './pages/admin-dashboard/admin-dashboard';
import { authGuard } from './guards/auth.guard';
import { Courses } from './pages/courses/courses';
import { Register } from './pages/register/register';
import { Jobs } from './pages/jobs/jobs';
import { Applications } from './pages/applications/applications';
import { ApplicationsStatus } from './pages/applications-status/applications-status';
import { AttendancePage } from './pages/attendance/attendance';
import { Assessments } from './pages/assessments/assessments';
import { Enrollments } from './pages/enrollments/enrollments';
import { Batches } from './pages/batches/batches';
import { CoursesManagement } from './pages/courses-management/courses-management';
import { JobsManagement } from './pages/jobs-management/jobs-management';
import { Profile } from './pages/profile/profile';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  { path: 'dashboard', component: Dashboard, canActivate: [authGuard] },
  { path: 'admin-dashboard', component: AdminDashboard, canActivate: [authGuard] },
  { path: 'profile', component: Profile, canActivate: [authGuard] },
  { path: 'courses', component: Courses, canActivate: [authGuard] },
  { path: 'courses-management', component: CoursesManagement, canActivate: [authGuard] },
  { path: 'batches', component: Batches, canActivate: [authGuard] },
  { path: 'jobs', component: Jobs, canActivate: [authGuard] },
  { path: 'jobs-management', component: JobsManagement, canActivate: [authGuard] },
  { path: 'applications', component: Applications, canActivate: [authGuard] },
  { path: 'applications-status', component: ApplicationsStatus, canActivate: [authGuard] },
  { path: 'enrollments', component: Enrollments, canActivate: [authGuard] },
  { path: 'attendance', component: AttendancePage, canActivate: [authGuard] },
  { path: 'assessments', component: Assessments, canActivate: [authGuard] },
  { path: '**', redirectTo: 'login' },
];

