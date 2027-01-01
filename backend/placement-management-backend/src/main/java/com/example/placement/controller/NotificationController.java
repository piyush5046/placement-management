package com.example.placement.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.example.placement.dto.NotificationResponse;
import com.example.placement.dto.UnreadCountResponse;
import com.example.placement.security.CurrentUser;
import com.example.placement.service.NotificationService;
import com.example.placement.service.NotificationStreamService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final CurrentUser currentUser;
    private final NotificationService notificationService;
    private final NotificationStreamService streamService;

    public NotificationController(
            CurrentUser currentUser,
            NotificationService notificationService,
            NotificationStreamService streamService) {

        this.currentUser = currentUser;
        this.notificationService = notificationService;
        this.streamService = streamService;
    }

    @GetMapping
    public List<NotificationResponse> getNotifications() {
        return notificationService.getForUser(currentUser.userId());
    }

    @GetMapping("/unread-count")
    public UnreadCountResponse getUnreadCount() {
        return new UnreadCountResponse(
                notificationService.getUnreadCount(currentUser.userId()));
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse markRead(@PathVariable Long id) {
        return notificationService.markRead(id, currentUser.userId());
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return streamService.subscribe(currentUser.userId());
    }
}
