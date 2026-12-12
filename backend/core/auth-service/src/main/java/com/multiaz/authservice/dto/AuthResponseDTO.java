package com.multiaz.authservice.dto;

public record AuthResponseDTO(
    String accessToken,
    String refreshToken
) {}
