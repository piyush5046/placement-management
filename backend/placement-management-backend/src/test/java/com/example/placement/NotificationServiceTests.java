package com.example.placement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.example.placement.dto.NotificationResponse;
import com.example.placement.entity.Job;
import com.example.placement.entity.JobApplication;
import com.example.placement.entity.Notification;
import com.example.placement.entity.Student;
import com.example.placement.entity.User;
import com.example.placement.repository.NotificationRepository;
import com.example.placement.repository.UserRepository;
import com.example.placement.service.NotificationService;
import com.example.placement.service.NotificationStreamService;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTests {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationStreamService streamService;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void applicationStatusChangeIsPersistedAndPublishedToStudent() {
        User studentUser = user(11L, 22L);
        Job job = new Job();
        job.setJobTitle("Software Engineer");
        job.setCompanyName("Example Co");
        JobApplication application = new JobApplication();
        application.setStudent(studentUser.getStudent());
        application.setJob(job);
        application.setStatus("SHORTLISTED");

        when(userRepository.findByStudentId(22L))
                .thenReturn(Optional.of(studentUser));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> {
                    Notification saved = invocation.getArgument(0);
                    saved.setId(31L);
                    saved.setCreatedAt(LocalDateTime.of(2027, 1, 2, 12, 0));
                    return saved;
                });

        notificationService.notifyApplicationStatusChanged(application);

        ArgumentCaptor<Notification> captor =
                ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        Notification saved = captor.getValue();
        assertEquals("APPLICATION_STATUS_CHANGED", saved.getType());
        assertEquals("Software Engineer at Example Co is now SHORTLISTED.",
                saved.getMessage().replace("Your application for ", ""));
        assertEquals("/applications", saved.getLink());
        assertFalse(saved.isRead());
        verify(streamService).publish(
                org.mockito.ArgumentMatchers.eq(11L),
                any(NotificationResponse.class));
    }

    @Test
    void newJobIsPersistedForEachStudentAccount() {
        User firstStudent = user(11L, 21L);
        User secondStudent = user(12L, 22L);
        List<Notification> savedNotifications = new ArrayList<>();
        when(userRepository.findByRoleIgnoreCase("STUDENT"))
                .thenReturn(List.of(firstStudent, secondStudent));
        when(notificationRepository.saveAll(
                org.mockito.ArgumentMatchers.<Iterable<Notification>>any()))
                .thenAnswer(invocation -> {
                    long id = 1;
                    Iterable<Notification> notifications =
                            invocation.getArgument(0);
                    for (Notification notification : notifications) {
                        notification.setId(id++);
                        notification.setCreatedAt(LocalDateTime.now());
                        savedNotifications.add(notification);
                    }
                    return savedNotifications;
                });
        Job job = new Job();
        job.setJobTitle("Data Analyst");
        job.setCompanyName("Example Co");

        notificationService.notifyStudentsOfNewJob(job);

        verify(notificationRepository).saveAll(
                org.mockito.ArgumentMatchers.<Iterable<Notification>>any());
        assertEquals(2, savedNotifications.size());
        verify(streamService, org.mockito.Mockito.times(2))
                .publish(any(Long.class), any(NotificationResponse.class));
    }

    @Test
    void userCannotMarkAnotherRecipientsNotificationRead() {
        when(notificationRepository.findByIdAndRecipientId(31L, 99L))
                .thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> notificationService.markRead(31L, 99L));

        verify(notificationRepository, never()).save(any(Notification.class));
    }

    private User user(Long userId, Long studentId) {
        Student student = new Student();
        student.setId(studentId);
        User user = new User();
        user.setId(userId);
        user.setRole("STUDENT");
        user.setStudent(student);
        return user;
    }
}
