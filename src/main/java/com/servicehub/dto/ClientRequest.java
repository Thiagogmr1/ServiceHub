package com.servicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastro ou substituição completa de um cliente")
public record ClientRequest(
        @Schema(description = "Nome completo do cliente", example = "Maria Silva", minLength = 2, maxLength = 100)
        @NotBlank(message = "name é obrigatório")
        @Size(min = 2, max = 100, message = "name deve ter entre 2 e 100 caracteres")
        String name,

        @Schema(description = "E-mail do cliente (não pode se repetir)", example = "maria@email.com")
        @NotBlank(message = "email é obrigatório")
        @Email(message = "email inválido")
        String email,

        @Schema(description = "Telefone de contato com DDD", example = "62999999999")
        @NotBlank(message = "phone é obrigatório")
        String phone) {
}
