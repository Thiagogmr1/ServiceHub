package com.servicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para atualização parcial de um prestador. Envie apenas os campos que deseja alterar")
public record ProviderPatchRequest(
        @Schema(description = "Novo nome do prestador", example = "João Silva", minLength = 2, maxLength = 100)
        @Size(min = 2, max = 100, message = "name deve ter entre 2 e 100 caracteres")
        String name,

        @Schema(description = "Novo e-mail do prestador", example = "joao.silva@email.com")
        @Email(message = "email inválido")
        String email,

        @Schema(description = "Novo telefone de contato", example = "62977776666")
        String phone,

        @Schema(description = "Novo serviço oferecido", example = "Manutenção hidráulica")
        String service) {
}
