package com.multiaz.authservice.dto;

import jakarta.validation.constraints.NotBlank;

public record LogoutRequestDTO(
    @NotBlank String refreshToken
) {}
