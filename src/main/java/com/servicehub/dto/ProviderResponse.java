package com.servicehub.dto;

import com.servicehub.model.Provider;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados de um prestador de serviço cadastrado")
public record ProviderResponse(
        @Schema(description = "Identificador único do prestador", example = "1")
        Long id,
        @Schema(description = "Nome do prestador", example = "João Eletricista")
        String name,
        @Schema(description = "E-mail do prestador", example = "joao@email.com")
        String email,
        @Schema(description = "Telefone de contato", example = "62999998888")
        String phone,
        @Schema(description = "Serviço oferecido", example = "Instalação elétrica")
        String service) {

    public static ProviderResponse from(Provider provider) {
        return new ProviderResponse(provider.getId(), provider.getName(), provider.getEmail(),
                provider.getPhone(), provider.getService());
    }
}
