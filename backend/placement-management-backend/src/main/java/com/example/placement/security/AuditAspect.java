package com.example.placement.security;

import com.example.placement.service.AuditService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AuditAspect {

    private final AuditService auditService;

    public AuditAspect(AuditService auditService) {
        this.auditService = auditService;
    }

    @Around("@annotation(audit)")
    public Object auditMethod(ProceedingJoinPoint joinPoint, Audit audit) throws Throwable {
        Object[] args = joinPoint.getArgs();
        Object oldValue = null;
        Long entityId = null;

        // Try to extract the entity ID and old value from arguments
        for (Object arg : args) {
            if (arg != null && arg.getClass().getSimpleName().equals("Long")) {
                entityId = (Long) arg;
                break;
            }
        }

        // If entityId not found as Long, try to get it from object field
        if (entityId == null) {
            for (Object arg : args) {
                if (arg != null && !arg.getClass().isPrimitive() && 
                    !arg.getClass().getName().startsWith("java.lang.String")) {
                    try {
                        if (arg.getClass().getDeclaredField("id") != null) {
                            arg.getClass().getDeclaredField("id").setAccessible(true);
                            Object idValue = arg.getClass().getDeclaredField("id").get(arg);
                            if (idValue instanceof Long) {
                                entityId = (Long) idValue;
                                break;
                            }
                        }
                    } catch (NoSuchFieldException e) {
                        // Continue searching
                    }
                }
            }
        }

        // Store old value if updating
        if ("UPDATE".equals(audit.action())) {
            for (Object arg : args) {
                if (arg != null && !arg.getClass().isPrimitive() && 
                    !arg.getClass().getName().startsWith("java.lang.")) {
                    oldValue = arg;
                    break;
                }
            }
        }

        Object result = joinPoint.proceed();

        if (entityId != null) {
            String action = audit.action();
            String entityType = audit.entityType().isEmpty() ? 
                getEntityTypeFromMethod(joinPoint) : audit.entityType();
            
            String description = action + " " + entityType;
            
            auditService.logAudit(action, entityType, entityId, oldValue, result, description);
        }

        return result;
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
