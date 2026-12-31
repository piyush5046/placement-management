package com.example.placement.service.impl;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.placement.entity.User;
import com.example.placement.entity.Student;
import com.example.placement.repository.UserRepository;
import com.example.placement.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository) {

        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public User registerUser(User user) {

        if (userRepository.existsByUsername(
                user.getUsername())) {

            throw new RuntimeException(
                    "Username already exists");
        }

        if (userRepository.existsByEmail(
                user.getEmail())) {

            throw new RuntimeException(
                    "Email already exists");
        }

        user.setPassword(
                passwordEncoder.encode(user.getPassword()));

        // Public registration must never be able to create privileged users.
        user.setRole("STUDENT");

        Student student = new Student();
        student.setName(user.getUsername());
        student.setEmail(user.getEmail());
        user.setStudent(student);

        return userRepository.save(user);
    }

    @Override
    public User loginUser(
            String username, String password) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Invalid username or password"));

        if (!passwordEncoder.matches(
                password, user.getPassword())) {

            throw new RuntimeException(
                    "Invalid username or password");
        }

        return user;
    }
}
