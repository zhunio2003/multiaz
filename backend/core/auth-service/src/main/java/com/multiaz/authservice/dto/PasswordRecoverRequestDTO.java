package com.multiaz.authservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PasswordRecoverRequestDTO(
    @NotBlank @Email String email
) {}
