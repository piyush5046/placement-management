package com.example.placement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record JobApplicationStatusRequest(
        @NotBlank
        @Pattern(regexp = "APPLIED|UNDER_REVIEW|SHORTLISTED|REJECTED|SELECTED")
        String status,
        String comments) {
}
