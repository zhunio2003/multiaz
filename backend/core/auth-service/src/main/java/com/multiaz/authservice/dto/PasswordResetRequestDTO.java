package com.multiaz.authservice.dto;

import jakarta.validation.constraints.NotBlank;

public record PasswordResetRequestDTO(
    @NotBlank String password,
    @NotBlank String token
) {}
