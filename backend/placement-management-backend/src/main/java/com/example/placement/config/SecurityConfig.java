package com.example.placement.config;

import org.springframework.context.annotation.*;
import org.springframework.security.authentication.*;
import org.springframework.security.config.annotation.authentication.configuration.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;

import com.example.placement.security.JwtAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(
                "http://localhost:4200",
                "http://localhost:4201",
                "http://127.0.0.1:4200",
                "http://127.0.0.1:4201",
                "http://[::1]:4200"));
        configuration.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> {})
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/auth/**",
                    "/error",
                    "/favicon.ico"
                ).permitAll()
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers(HttpMethod.GET,
                    "/api/courses/**",
                    "/api/batches/**",
                    "/api/jobs/**"
                ).hasAnyRole("ADMIN", "TRAINER", "STUDENT")
                .requestMatchers(HttpMethod.POST, "/api/courses/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/courses/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/courses/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/students/**")
                    .hasRole("ADMIN")
                .requestMatchers("/api/students/**")
                    .hasAnyRole("ADMIN", "STUDENT")
                .requestMatchers("/api/batches/**")
                    .hasAnyRole("ADMIN", "TRAINER")
                .requestMatchers(HttpMethod.GET,
                    "/api/attendance/**", "/api/assessments/**")
                    .hasAnyRole("ADMIN", "TRAINER", "STUDENT")
                .requestMatchers("/api/attendance/**", "/api/assessments/**")
                    .hasAnyRole("ADMIN", "TRAINER")
                .requestMatchers(HttpMethod.GET, "/api/applications/**")
                    .hasAnyRole("ADMIN", "STUDENT", "TRAINER")
                .requestMatchers(HttpMethod.PATCH, "/api/applications/**")
                    .hasRole("ADMIN")
                .requestMatchers("/api/applications/**")
                    .hasAnyRole("ADMIN", "STUDENT")
                .requestMatchers("/api/jobs/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/enrollments/student/**")
                    .hasAnyRole("ADMIN", "TRAINER", "STUDENT")
                .requestMatchers(HttpMethod.GET, "/api/enrollments/**")
                    .hasAnyRole("ADMIN", "TRAINER")
                .requestMatchers("/api/enrollments/**")
                    .hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
