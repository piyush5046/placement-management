package com.example.placement.service;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.example.placement.dto.NotificationResponse;

@Service
public class NotificationStreamService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(NotificationStreamService.class);

    private final ConcurrentHashMap<Long, Set<SseEmitter>> subscribers =
            new ConcurrentHashMap<>();

    public SseEmitter subscribe(Long userId) {
        SseEmitter emitter = new SseEmitter(0L);
        Set<SseEmitter> userSubscribers = subscribers.computeIfAbsent(
                userId, key -> new CopyOnWriteArraySet<>());
        userSubscribers.add(emitter);
        emitter.onCompletion(() -> remove(userId, emitter));
        emitter.onTimeout(() -> {
            remove(userId, emitter);
            emitter.complete();
        });
        emitter.onError(error -> remove(userId, emitter));

        try {
            emitter.send(SseEmitter.event()
                    .name("connected")
                    .data("connected"));
        } catch (IOException exception) {
            remove(userId, emitter);
            emitter.completeWithError(exception);
        }
        return emitter;
    }

    public void publish(Long userId, NotificationResponse notification) {
        Set<SseEmitter> userSubscribers = subscribers.get(userId);
        if (userSubscribers == null) {
            return;
        }

        for (SseEmitter emitter : userSubscribers) {
            try {
                emitter.send(SseEmitter.event()
                        .name("notification")
                        .id(notification.id().toString())
                        .data(notification));
            } catch (IOException exception) {
                close(userId, emitter, exception);
            }
        }
    }

    @Scheduled(fixedRate = 25000)
    public void sendHeartbeats() {
        subscribers.forEach((userId, userSubscribers) ->
                userSubscribers.forEach(emitter -> {
                    try {
                        emitter.send(SseEmitter.event().comment("keepalive"));
                    } catch (IOException exception) {
                        close(userId, emitter, exception);
                    }
                }));
    }

    private void close(Long userId, SseEmitter emitter, IOException exception) {
        LOGGER.debug("Closing disconnected notification stream for user {}",
                userId, exception);
        remove(userId, emitter);
        emitter.completeWithError(exception);
    }

    private void remove(Long userId, SseEmitter emitter) {
        subscribers.computeIfPresent(userId, (key, userSubscribers) -> {
            userSubscribers.remove(emitter);
            return userSubscribers.isEmpty() ? null : userSubscribers;
        });
    }
}
