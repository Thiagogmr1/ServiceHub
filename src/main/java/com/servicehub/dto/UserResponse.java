package com.servicehub.dto;

import com.servicehub.model.Role;
import com.servicehub.model.User;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados de um usuário registrado")
public record UserResponse(
        @Schema(description = "Identificador único do usuário", example = "1")
        Long id,
        @Schema(description = "E-mail do usuário", example = "maria@email.com")
        String email,
        @Schema(description = "Perfil de acesso do usuário", example = "CLIENT")
        Role role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getRole());
    }
}
