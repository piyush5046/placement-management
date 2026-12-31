package com.example.placement.controller;

import java.util.Map;
import java.util.HashMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import com.example.placement.entity.User;
import com.example.placement.entity.Student;
import com.example.placement.security.JwtService;
import com.example.placement.repository.UserRepository;
import com.example.placement.service.UserService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {
        "http://localhost:4200",
        "http://localhost:4201"
})
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    public AuthController(
            UserService userService,
            AuthenticationManager authenticationManager,
            UserDetailsService userDetailsService,
            JwtService jwtService,
            UserRepository userRepository) {

        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<User> register(
            @RequestBody User user) {

        User savedUser = userService.registerUser(user);

        savedUser.setPassword(null);

        return new ResponseEntity<>(
                savedUser, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {

        String username = request.get("username");
        String password = request.get("password");

        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(username, password)
        );

        UserDetails userDetails =
            userDetailsService.loadUserByUsername(username);

        String token = jwtService.generateToken(userDetails);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Login successful");
        response.put("token", token);
        response.put("type", "Bearer");
        response.put("userId", user.getId());
        response.put("role", user.getRole());

        // Repair older accounts that were created before student profiles
        // were linked during registration.
        if (user.getStudent() == null) {
            Student student = new Student();
            student.setName(user.getUsername());
            student.setEmail(user.getEmail());
            user.setStudent(student);
            user = userRepository.save(user);
        }

        response.put("studentId", user.getStudent().getId());

        return ResponseEntity.ok(response);
    }
}
