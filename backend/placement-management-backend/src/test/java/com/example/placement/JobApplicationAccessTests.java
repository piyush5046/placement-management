package com.example.placement;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.placement.controller.JobApplicationController;
import com.example.placement.entity.Student;
import com.example.placement.entity.User;
import com.example.placement.repository.UserRepository;
import com.example.placement.security.CurrentUser;
import com.example.placement.service.JobApplicationService;

class JobApplicationAccessTests {

    private final UserRepository users = mock(UserRepository.class);
    private final JobApplicationService service = mock(JobApplicationService.class);
    private final JobApplicationController controller =
            new JobApplicationController(service, new CurrentUser(users));

    @BeforeEach
    void signInAsStudentOne() {
        Student student = mock(Student.class);
        when(student.getId()).thenReturn(1L);
        User user = new User();
        user.setStudent(student);
        when(users.findByUsername("a")).thenReturn(java.util.Optional.of(user));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "a", null, AuthorityUtils.createAuthorityList("ROLE_STUDENT")));
    }

    @AfterEach
    void signOut() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void studentCannotListAnotherStudentsApplications() {
        assertThrows(AccessDeniedException.class, () -> controller.getByStudent(2L));
        verifyNoInteractions(service);
    }
}
