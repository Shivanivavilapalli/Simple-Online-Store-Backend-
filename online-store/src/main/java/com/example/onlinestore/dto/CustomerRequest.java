package com.example.onlinestore.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerRequest(
    @NotBlank(message = "Customer name cannot be empty")
    String name,

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid format")
    String email
) {}
