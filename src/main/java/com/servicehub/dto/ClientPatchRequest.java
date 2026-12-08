package com.servicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para atualização parcial de um cliente. Envie apenas os campos que deseja alterar")
public record ClientPatchRequest(
        @Schema(description = "Novo nome do cliente", example = "Maria Souza", minLength = 2, maxLength = 100)
        @Size(min = 2, max = 100, message = "name deve ter entre 2 e 100 caracteres")
        String name,

        @Schema(description = "Novo e-mail do cliente", example = "maria.souza@email.com")
        @Email(message = "email inválido")
        String email,

        @Schema(description = "Novo telefone de contato", example = "62988887777")
        String phone) {
}
