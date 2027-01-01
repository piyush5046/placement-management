package com.example.placement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.placement.entity.JobApplication;
import com.example.placement.repository.JobApplicationRepository;
import com.example.placement.repository.JobRepository;
import com.example.placement.repository.StudentRepository;
import com.example.placement.service.NotificationService;
import com.example.placement.service.impl.JobApplicationServiceImpl;

@ExtendWith(MockitoExtension.class)
class JobApplicationNotificationTests {

    @Mock
    private JobApplicationRepository applicationRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private JobApplicationServiceImpl applicationService;

    @Test
    void changedStatusCreatesNotification() {
        JobApplication application = new JobApplication();
        application.setId(7L);
        application.setStatus("APPLIED");
        when(applicationRepository.findById(7L))
                .thenReturn(Optional.of(application));
        when(applicationRepository.save(application)).thenReturn(application);

        JobApplication updated =
                applicationService.updateApplicationStatus(7L, "SELECTED");

        assertEquals("SELECTED", updated.getStatus());
        verify(notificationService)
                .notifyApplicationStatusChanged(application);
    }

    @Test
    void unchangedStatusDoesNotCreateDuplicateNotification() {
        JobApplication application = new JobApplication();
        application.setId(7L);
        application.setStatus("APPLIED");
        when(applicationRepository.findById(7L))
                .thenReturn(Optional.of(application));

        applicationService.updateApplicationStatus(7L, "APPLIED");

        verify(applicationRepository, never()).save(application);
        verify(notificationService, never())
                .notifyApplicationStatusChanged(application);
    }

    @Test
    void fullApplicationUpdateAlsoNotifiesWhenStatusChanges() {
        JobApplication existing = new JobApplication();
        existing.setId(7L);
        existing.setStatus("APPLIED");
        when(applicationRepository.findById(7L))
                .thenReturn(Optional.of(existing));
        when(applicationRepository.save(existing)).thenReturn(existing);
        JobApplication update = new JobApplication();
        update.setStatus("UNDER_REVIEW");
        update.setApplicationDate(LocalDate.of(2027, 1, 2));

        applicationService.updateApplication(7L, update, null, null);

        verify(notificationService)
                .notifyApplicationStatusChanged(existing);
    }
}
