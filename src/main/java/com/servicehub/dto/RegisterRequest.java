package com.servicehub.dto;

import com.servicehub.model.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para registro de um novo usuário")
public record RegisterRequest(
        @Schema(description = "Nome completo", example = "Maria Silva")
        @NotBlank(message = "fullName é obrigatório")
        @Size(min = 2, max = 100, message = "fullName deve ter entre 2 e 100 caracteres")
        String fullName,

        @Schema(description = "E-mail do usuário (não pode se repetir)", example = "maria@email.com")
        @NotBlank(message = "email é obrigatório")
        @Email(message = "email inválido")
        @Size(max = 255, message = "email deve ter até 255 caracteres")
        String email,

        @Schema(description = "Senha com 8 a 72 caracteres, uma letra maiúscula e um número",
                example = "Senha1234", minLength = 8)
        @NotBlank(message = "password é obrigatório")
        @Size(min = 8, max = 72, message = "password deve ter entre 8 e 72 caracteres")
        @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d).+$",
                message = "password deve conter ao menos uma letra maiúscula e um número")
        String password,

        @Schema(description = "Perfil de acesso (CLIENT ou PROVIDER)", example = "CLIENT")
        @NotNull(message = "role é obrigatória")
        Role role) {
}