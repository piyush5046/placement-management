package com.example.placement.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import com.example.placement.dto.NotificationResponse;
import com.example.placement.entity.Job;
import com.example.placement.entity.JobApplication;
import com.example.placement.entity.Notification;
import com.example.placement.entity.User;
import com.example.placement.repository.NotificationRepository;
import com.example.placement.repository.UserRepository;

@Service
public class NotificationService {

    private static final String APPLICATION_STATUS_CHANGED =
            "APPLICATION_STATUS_CHANGED";
    private static final String NEW_JOB_POSTED = "NEW_JOB_POSTED";

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationStreamService streamService;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository,
            NotificationStreamService streamService) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.streamService = streamService;
    }

    public List<NotificationResponse> getForUser(Long userId) {
        return notificationRepository
                .findTop50ByRecipientIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByRecipientIdAndReadFalse(userId);
    }

    public NotificationResponse markRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository
                .findByIdAndRecipientId(notificationId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Notification not found"));

        if (!notification.isRead()) {
            notification.setRead(true);
            notification = notificationRepository.save(notification);
        }
        return toResponse(notification);
    }

    public void notifyApplicationStatusChanged(
            JobApplication application) {

        Long studentId = application.getStudent().getId();
        userRepository.findByStudentId(studentId).ifPresent(user -> {
            Job job = application.getJob();
            Notification notification = create(
                    user,
                    APPLICATION_STATUS_CHANGED,
                    "Application status updated",
                    "Your application for " + job.getJobTitle()
                            + " at " + job.getCompanyName()
                            + " is now " + application.getStatus() + ".",
                    "/applications");
            Notification saved = notificationRepository.save(notification);
            publishAfterCommit(user.getId(), toResponse(saved));
        });
    }

    public void notifyStudentsOfNewJob(Job job) {
        List<User> students = userRepository.findByRoleIgnoreCase("STUDENT");
        List<Notification> notifications = students.stream()
                .map(user -> create(
                        user,
                        NEW_JOB_POSTED,
                        "New job opportunity",
                        job.getJobTitle() + " at " + job.getCompanyName()
                                + " is now open.",
                        "/jobs"))
                .toList();

        if (notifications.isEmpty()) {
            return;
        }

        notificationRepository.saveAll(notifications).forEach(saved ->
                publishAfterCommit(
                        saved.getRecipient().getId(), toResponse(saved)));
    }

    private Notification create(
            User recipient,
            String type,
            String title,
            String message,
            String link) {

        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setLink(link);
        return notification;
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getLink(),
                notification.isRead(),
                notification.getCreatedAt());
    }

    private void publishAfterCommit(
            Long userId,
            NotificationResponse response) {

        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            streamService.publish(userId, response);
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        streamService.publish(userId, response);
                    }
                });
    }
}
