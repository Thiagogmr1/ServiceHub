package com.servicehub.dto;

import com.servicehub.model.Client;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados de um cliente cadastrado")
public record ClientResponse(
        @Schema(description = "Identificador único do cliente", example = "1")
        Long id,
        @Schema(description = "Nome completo do cliente", example = "Maria Silva")
        String name,
        @Schema(description = "E-mail do cliente", example = "maria@email.com")
        String email,
        @Schema(description = "Telefone de contato", example = "62999999999")
        String phone) {

    public static ClientResponse from(Client client) {
        return new ClientResponse(client.getId(), client.getName(), client.getEmail(), client.getPhone());
    }
}
