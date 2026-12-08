package com.servicehub.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Map;

@Schema(description = "Formato padrão das respostas de erro da API")
public record ErrorResponse(
        @Schema(description = "Momento em que o erro ocorreu", example = "2026-12-08T10:15:30Z")
        Instant timestamp,
        @Schema(description = "Código de status HTTP", example = "404")
        int status,
        @Schema(description = "Descrição do status HTTP", example = "Not Found")
        String error,
        @Schema(description = "Mensagem explicando o erro", example = "Client não encontrado: 99")
        String message,
        @Schema(description = "Erros de validação por campo (quando houver)", example = "{\"email\": \"email inválido\"}")
        Map<String, String> errors) {
}
