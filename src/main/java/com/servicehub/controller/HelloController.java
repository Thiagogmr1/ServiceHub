package com.servicehub.controller;

import com.servicehub.dto.StatusResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Status", description = "Endpoints públicos para verificar se a API está no ar")
@SecurityRequirements
public class HelloController {

    @GetMapping("/hello")
    @Operation(summary = "Testar a API",
            description = "Retorna uma mensagem simples confirmando que a API está funcionando.",
            operationId = "hello")
    @ApiResponse(responseCode = "200", description = "API funcionando")
    public String hello() {
        return "ServiceHub API funcionando!";
    }

    @GetMapping("/status")
    @Operation(summary = "Consultar status resumido",
            description = "Retorna o status e a versão da API em texto simples.",
            operationId = "getStatus")
    @ApiResponse(responseCode = "200", description = "Status retornado com sucesso")
    public String status() {
        return "OK - v1.0";
    }

    @GetMapping("/info")
    @Operation(summary = "Consultar informações da API",
            description = "Retorna o status, a versão e uma mensagem da API em formato JSON.",
            operationId = "getInfo")
    @ApiResponse(responseCode = "200", description = "Informações retornadas com sucesso")
    public StatusResponse info() {
        return new StatusResponse("OK", "1.0.0", "ServiceHub API operacional");
    }
}
