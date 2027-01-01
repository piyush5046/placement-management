package com.example.placement.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.example.placement.repository.UserRepository;

@Component
public class CurrentUser {

    private final UserRepository userRepository;

    public CurrentUser(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean isStudent() {
        return authentication().getAuthorities().stream()
                .anyMatch(a -> "ROLE_STUDENT".equals(a.getAuthority()));
    }

    public Long userId() {
        return userRepository.findByUsername(authentication().getName())
                .map(user -> user.getId())
                .orElseThrow(() -> new AccessDeniedException("User not found"));
    }

    public Long studentId() {
        return userRepository.findByUsername(authentication().getName())
                .map(user -> user.getStudent())
                .map(student -> student.getId())
                .orElseThrow(() -> new AccessDeniedException("No student profile"));
    }

    /** Students may only reach their own records; staff may reach any. */
    public void requireAccessTo(Long ownerStudentId) {
        if (isStudent() && !studentId().equals(ownerStudentId)) {
            throw new AccessDeniedException("You can only access your own records");
        }
    }

    private Authentication authentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
