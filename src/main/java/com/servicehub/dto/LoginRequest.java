package com.servicehub.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciais para autenticação")
public record LoginRequest(
        @Schema(description = "E-mail cadastrado (também aceito no campo username)", example = "admin@servicehub.com")
        @JsonAlias("username")
        @NotBlank(message = "email é obrigatório")
        String email,

        @Schema(description = "Senha do usuário", example = "Admin123")
        @NotBlank(message = "password é obrigatório")
        String password) {
}
