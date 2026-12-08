package com.servicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Situação atual da API")
public record StatusResponse(
        @Schema(description = "Estado da API", example = "OK")
        String status,
        @Schema(description = "Versão da API", example = "1.0.0")
        String versao,
        @Schema(description = "Mensagem descritiva", example = "ServiceHub API operacional")
        String mensagem) {
}
