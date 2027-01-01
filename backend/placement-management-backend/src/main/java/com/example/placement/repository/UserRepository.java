package com.example.placement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.placement.entity.User;

public interface UserRepository
        extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByStudentId(Long studentId);

    List<User> findByRoleIgnoreCase(String role);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}