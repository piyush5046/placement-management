import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { timeout } from 'rxjs';
import { Course, CourseService } from '../../services/course.service';

@Component({
  selector: 'app-courses',
  imports: [RouterLink],
  templateUrl: './courses.html',
  styleUrl: './courses.css',
})
export class Courses implements OnInit {
  private readonly courseService = inject(CourseService);
  courses: Course[] = [];
  isLoading = true;
  errorMessage = '';

  ngOnInit(): void {
    this.courseService.getCourses().pipe(timeout(10000)).subscribe({
      next: courses => {
        this.courses = courses;
        this.isLoading = false;
      },
      error: () => {
        this.errorMessage = 'Unable to load courses.';
        this.isLoading = false;
      },
    });
  }
}
