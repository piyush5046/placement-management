import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, describe, expect, it } from 'vitest';
import { ApplicationService } from './application.service';

describe('ApplicationService', () => {
  let httpTesting: HttpTestingController;

  afterEach(() => {
    httpTesting.verify();
  });

  it('patches the application status endpoint', async () => {
    await TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    }).compileComponents();
    httpTesting = TestBed.inject(HttpTestingController);
    const service = TestBed.inject(ApplicationService);
    const statusUpdate = { status: 'SHORTLISTED' as const, comments: 'Strong match' };
    const requestPromise = new Promise<void>(resolve => {
      service.updateStatus(12, statusUpdate).subscribe(() => resolve());
    });

    const request = httpTesting.expectOne(
      'http://localhost:8080/api/applications/12/status',
    );
    expect(request.request.method).toBe('PATCH');
    expect(request.request.body).toEqual(statusUpdate);
    request.flush({ id: 12, status: 'SHORTLISTED' });
    await requestPromise;
  });
});
