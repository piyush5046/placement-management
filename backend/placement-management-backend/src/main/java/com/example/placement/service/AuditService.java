package com.example.placement.service;

import com.example.placement.entity.AuditLog;
import com.example.placement.entity.User;
import com.example.placement.repository.AuditLogRepository;
import com.example.placement.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public AuditService(AuditLogRepository auditLogRepository, 
                       UserRepository userRepository) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
    }

    public void logAudit(String action, String entityType, Long entityId, 
                        Object oldValue, Object newValue, String description) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated()) {
                return;
            }

            String username = authentication.getName();
            User user = userRepository.findByUsername(username).orElse(null);

            if (user == null) {
                return;
            }

            String oldValueStr = oldValue != null ? oldValue.toString() : null;
            String newValueStr = newValue != null ? newValue.toString() : null;

            AuditLog auditLog = new AuditLog(
                user,
                action,
                entityType,
                entityId,
                oldValueStr,
                newValueStr,
                LocalDateTime.now(),
                description
            );

            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            System.err.println("Error logging audit: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void logRoute(String route) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated()) {
                return;
            }

            String username = authentication.getName();
            User user = userRepository.findByUsername(username).orElse(null);

            if (user == null) {
                return;
            }

            AuditLog auditLog = new AuditLog(
                user,
                "ROUTE_NAVIGATION",
                "ROUTE",
                0L,
                null,
                route,
                LocalDateTime.now(),
                "User navigated to " + route
            );

            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            System.err.println("Error logging route: " + e.getMessage());
        }
    }

    public Page<AuditLog> getAllAuditLogs(Pageable pageable) {
        return auditLogRepository.findAll(pageable);
    }

    public Page<AuditLog> getAuditLogsByUser(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return Page.empty(pageable);
        }
        return auditLogRepository.findByUser(user, pageable);
    }

    public Page<AuditLog> getAuditLogsByEntityType(String entityType, Pageable pageable) {
        return auditLogRepository.findByEntityType(entityType, pageable);
    }

    public Page<AuditLog> getAuditLogsByAction(String action, Pageable pageable) {
        return auditLogRepository.findByAction(action, pageable);
    }

    public Page<AuditLog> getAuditLogsByUserAndAction(Long userId, String action, Pageable pageable) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return Page.empty(pageable);
        }
        return auditLogRepository.findByUserAndAction(user, action, pageable);
    }

    public Page<AuditLog> getAuditLogsByDateRange(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable) {
        return auditLogRepository.findByTimestampBetween(startTime, endTime, pageable);
    }

    public List<AuditLog> getAuditLogsByEntity(String entityType, Long entityId) {
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId);
    }

    public List<AuditLog> getAuditLogsByUserAndEntityType(Long userId, String entityType) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return List.of();
        }
        return auditLogRepository.findByUserAndEntityType(user, entityType);
    }

    public Page<AuditLog> getRecentAuditsByUser(Long userId, LocalDateTime startTime, Pageable pageable) {
        return auditLogRepository.findRecentAuditsByUser(userId, startTime, pageable);
    }

    public boolean isCurrentUser(Long userId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElse(null);
        return user != null && user.getId().equals(userId);
    }
}
