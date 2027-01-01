package com.example.placement.controller;

import com.example.placement.dto.AuditLogResponse;
import com.example.placement.entity.AuditLog;
import com.example.placement.service.AuditService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/audit-logs")
@CrossOrigin(origins = "http://localhost:4200")
public class AuditLogController {

    private final AuditService auditService;

    public AuditLogController(AuditService auditService) {
        this.auditService = auditService;
    }

    @PostMapping("/route")
    public ResponseEntity<String> logRoute(@RequestParam String route) {
        auditService.logRoute(route);
        return ResponseEntity.ok("Route logged successfully");
    }

    @GetMapping("/routes")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<AuditLogResponse>> getRouteAuditLogs(Pageable pageable) {
        Page<AuditLog> auditLogs = auditService.getAuditLogsByAction("ROUTE_NAVIGATION", pageable);
        Page<AuditLogResponse> response = auditLogs.map(this::convertToResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/routes/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or @auditService.isCurrentUser(#userId)")
    public ResponseEntity<Page<AuditLogResponse>> getUserRouteAuditLogs(
            @PathVariable Long userId,
            Pageable pageable) {
        Page<AuditLog> auditLogs = auditService.getAuditLogsByUserAndAction(userId, "ROUTE_NAVIGATION", pageable);
        Page<AuditLogResponse> response = auditLogs.map(this::convertToResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<AuditLogResponse>> getAllAuditLogs(Pageable pageable) {
        Page<AuditLog> auditLogs = auditService.getAllAuditLogs(pageable);
        Page<AuditLogResponse> response = auditLogs.map(this::convertToResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or @auditService.isCurrentUser(#userId)")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogsByUser(
            @PathVariable Long userId,
            Pageable pageable) {
        Page<AuditLog> auditLogs = auditService.getAuditLogsByUser(userId, pageable);
        Page<AuditLogResponse> response = auditLogs.map(this::convertToResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/entity-type/{entityType}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogsByEntityType(
            @PathVariable String entityType,
            Pageable pageable) {
        Page<AuditLog> auditLogs = auditService.getAuditLogsByEntityType(entityType, pageable);
        Page<AuditLogResponse> response = auditLogs.map(this::convertToResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/action/{action}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogsByAction(
            @PathVariable String action,
            Pageable pageable) {
        Page<AuditLog> auditLogs = auditService.getAuditLogsByAction(action, pageable);
        Page<AuditLogResponse> response = auditLogs.map(this::convertToResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/date-range")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogsByDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate,
            Pageable pageable) {
        LocalDateTime startTime = LocalDateTime.parse(startDate);
        LocalDateTime endTime = LocalDateTime.parse(endDate);
        
        Page<AuditLog> auditLogs = auditService.getAuditLogsByDateRange(startTime, endTime, pageable);
        Page<AuditLogResponse> response = auditLogs.map(this::convertToResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/entity/{entityType}/{entityId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AuditLogResponse>> getAuditLogsByEntity(
            @PathVariable String entityType,
            @PathVariable Long entityId) {
        List<AuditLog> auditLogs = auditService.getAuditLogsByEntity(entityType, entityId);
        List<AuditLogResponse> response = auditLogs.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}/entity-type/{entityType}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AuditLogResponse>> getAuditLogsByUserAndEntityType(
            @PathVariable Long userId,
            @PathVariable String entityType) {
        List<AuditLog> auditLogs = auditService.getAuditLogsByUserAndEntityType(userId, entityType);
        List<AuditLogResponse> response = auditLogs.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    private AuditLogResponse convertToResponse(AuditLog auditLog) {
        return new AuditLogResponse(
            auditLog.getId(),
            auditLog.getUser().getId(),
            auditLog.getUser().getUsername(),
            auditLog.getAction(),
            auditLog.getEntityType(),
            auditLog.getEntityId(),
            auditLog.getOldValue(),
            auditLog.getNewValue(),
            auditLog.getTimestamp(),
            auditLog.getDescription()
        );
    }
}
