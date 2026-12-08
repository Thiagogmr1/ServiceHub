package com.servicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token de acesso retornado após o login")
public record AuthResponse(
        @Schema(description = "Token JWT a ser enviado no header Authorization", example = "eyJhbGciOiJIUzI1NiJ9...")
        String accessToken,
        @Schema(description = "Tipo do token", example = "Bearer")
        String tokenType,
        @Schema(description = "Validade do token em segundos", example = "86400")
        long expiresIn) {
}