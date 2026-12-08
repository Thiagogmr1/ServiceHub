package com.servicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastro ou substituição completa de um prestador de serviço")
public record ProviderRequest(
        @Schema(description = "Nome do prestador", example = "João Eletricista", minLength = 2, maxLength = 100)
        @NotBlank(message = "name é obrigatório")
        @Size(min = 2, max = 100, message = "name deve ter entre 2 e 100 caracteres")
        String name,

        @Schema(description = "E-mail do prestador (não pode se repetir)", example = "joao@email.com")
        @NotBlank(message = "email é obrigatório")
        @Email(message = "email inválido")
        String email,

        @Schema(description = "Telefone de contato com DDD", example = "62999998888")
        @NotBlank(message = "phone é obrigatório")
        String phone,

        @Schema(description = "Serviço oferecido pelo prestador", example = "Instalação elétrica")
        @NotBlank(message = "service é obrigatório")
        String service) {
}
