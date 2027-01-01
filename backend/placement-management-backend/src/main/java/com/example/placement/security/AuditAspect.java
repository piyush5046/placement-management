package com.example.placement.security;

import com.example.placement.service.AuditService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.lang.reflect.InvocationTargetException;

@Aspect
@Component
public class AuditAspect {

    private final AuditService auditService;

    public AuditAspect(AuditService auditService) {
        this.auditService = auditService;
    }

    @Around("@annotation(audit)")
    public Object auditMethod(ProceedingJoinPoint joinPoint, Audit audit) throws Throwable {
        Object result = joinPoint.proceed();
        Long entityId = resolveEntityId(result, joinPoint.getArgs());

        if (entityId != null) {
            String action = audit.action();
            String entityType = audit.entityType().isEmpty() ? 
                getEntityTypeFromMethod(joinPoint) : audit.entityType();
            String description = action + " " + entityType;
            auditService.logAudit(action, entityType, entityId, description);
        }

        return result;
    }

    private Long resolveEntityId(Object result, Object[] args) {
        if (result instanceof Long id) {
            return id;
        }

        if (result != null) {
            try {
                Object id = result.getClass().getMethod("getId").invoke(result);
                if (id instanceof Long entityId) {
                    return entityId;
                }
            } catch (NoSuchMethodException | IllegalAccessException
                     | InvocationTargetException ignored) {
                // Fall back to an ID argument for operations that return no entity.
            }
        }

        for (Object arg : args) {
            if (arg instanceof Long id) {
                return id;
            }
        }
        return null;
    }

    private String getEntityTypeFromMethod(ProceedingJoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        
        if (methodName.contains("Student")) return "Student";
        if (methodName.contains("Course")) return "Course";
        if (methodName.contains("Job")) return "Job";
        if (methodName.contains("Enrollment")) return "Enrollment";
        if (methodName.contains("Application")) return "JobApplication";
        if (methodName.contains("Attendance")) return "Attendance";
        if (methodName.contains("Assessment")) return "Assessment";
        if (methodName.contains("Batch")) return "Batch";
        
        return "Unknown";
    }
}
