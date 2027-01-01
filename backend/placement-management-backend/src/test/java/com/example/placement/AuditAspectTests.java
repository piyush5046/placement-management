package com.example.placement;

import static org.mockito.Mockito.*;

import com.example.placement.entity.Student;
import com.example.placement.security.Audit;
import com.example.placement.security.AuditAspect;
import com.example.placement.service.AuditService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.Test;

class AuditAspectTests {

    private final AuditService auditService = mock(AuditService.class);
    private final AuditAspect auditAspect = new AuditAspect(auditService);

    @Test
    void createUsesSavedEntityIdWithoutLoggingStudentData() throws Throwable {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Audit audit = mockAudit("CREATE", "Student");
        Student student = new Student();
        student.setId(42L);
        student.setEmail("student@example.test");
        when(joinPoint.proceed()).thenReturn(student);
        when(joinPoint.getArgs()).thenReturn(new Object[] {17L, 24L, student});

        auditAspect.auditMethod(joinPoint, audit);

        verify(auditService).logAudit("CREATE", "Student", 42L, "CREATE Student");
    }

    @Test
    void deleteUsesIdArgumentWhenServiceReturnsNoEntity() throws Throwable {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Audit audit = mockAudit("DELETE", "Student");
        when(joinPoint.proceed()).thenReturn(null);
        when(joinPoint.getArgs()).thenReturn(new Object[] {42L});

        auditAspect.auditMethod(joinPoint, audit);

        verify(auditService).logAudit("DELETE", "Student", 42L, "DELETE Student");
    }

    @Test
    void failedMutationDoesNotCreateAnAuditEntry() throws Throwable {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Audit audit = mockAudit("UPDATE", "Student");
        when(joinPoint.proceed()).thenThrow(new IllegalStateException("update failed"));

        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalStateException.class,
                () -> auditAspect.auditMethod(joinPoint, audit));

        verifyNoInteractions(auditService);
    }

    private Audit mockAudit(String action, String entityType) {
        Audit audit = mock(Audit.class);
        when(audit.action()).thenReturn(action);
        when(audit.entityType()).thenReturn(entityType);
        return audit;
    }
}
