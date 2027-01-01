package com.example.placement.repository;

import com.example.placement.entity.AuditLog;
import com.example.placement.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findByUser(User user, Pageable pageable);

    Page<AuditLog> findByEntityType(String entityType, Pageable pageable);

    Page<AuditLog> findByAction(String action, Pageable pageable);

    Page<AuditLog> findByTimestampBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    @Query("SELECT al FROM AuditLog al WHERE al.user = :user AND al.action = :action ORDER BY al.timestamp DESC")
    Page<AuditLog> findByUserAndAction(@Param("user") User user, @Param("action") String action, Pageable pageable);

    @Query("SELECT al FROM AuditLog al WHERE al.user = :user AND al.entityType = :entityType ORDER BY al.timestamp DESC")
    List<AuditLog> findByUserAndEntityType(@Param("user") User user, @Param("entityType") String entityType);

    @Query("SELECT al FROM AuditLog al WHERE al.entityType = :entityType AND al.entityId = :entityId ORDER BY al.timestamp DESC")
    List<AuditLog> findByEntityTypeAndEntityId(@Param("entityType") String entityType, @Param("entityId") Long entityId);

    @Query("SELECT al FROM AuditLog al WHERE al.user.id = :userId AND al.timestamp >= :startTime ORDER BY al.timestamp DESC")
    Page<AuditLog> findRecentAuditsByUser(@Param("userId") Long userId, @Param("startTime") LocalDateTime startTime, Pageable pageable);
}
