package com.servicehub.controller;

import com.servicehub.dto.ProviderPatchRequest;
import com.servicehub.dto.ProviderRequest;
import com.servicehub.dto.ProviderResponse;
import com.servicehub.exception.ErrorResponse;
import com.servicehub.service.ProviderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/providers")
@Tag(name = "Prestadores", description = "Cadastro e gerenciamento de prestadores de serviço da plataforma ServiceHub")
public class ProviderController {

    private final ProviderService providerService;

    public ProviderController(ProviderService providerService) {
        this.providerService = providerService;
    }

    @GetMapping
    @Operation(summary = "Listar prestadores",
            description = "Retorna todos os prestadores de serviço cadastrados. Requer autenticação.",
            operationId = "listProviders")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de prestadores retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autenticado", content = @Content)
    })
    public List<ProviderResponse> findAll() {
        return providerService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar prestador por ID",
            description = "Retorna os dados de um prestador a partir do seu identificador único. Requer autenticação.",
            operationId = "getProviderById")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Prestador encontrado"),
            @ApiResponse(responseCode = "400", description = "Identificador inválido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Não autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Prestador não encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ProviderResponse findById(
            @Parameter(description = "ID único do prestador", example = "1", required = true)
            @PathVariable Long id) {
        return providerService.findById(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROVIDER')")
    @Operation(summary = "Criar prestador",
            description = "Cadastra um novo prestador. O header Location da resposta traz a URI do recurso criado.",
            operationId = "createProvider")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Prestador criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Não autenticado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Perfil sem permissão",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "E-mail já cadastrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ProviderResponse> create(@Valid @RequestBody ProviderRequest request) {
        ProviderResponse created = providerService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PROVIDER')")
    @Operation(summary = "Substituir prestador",
            description = "Substitui todos os dados de um prestador. Todos os campos devem ser enviados.",
            operationId = "replaceProvider")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Prestador atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Não autenticado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Perfil sem permissão",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Prestador não encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "E-mail já cadastrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ProviderResponse update(
            @Parameter(description = "ID único do prestador", example = "1", required = true)
            @PathVariable Long id,
            @Valid @RequestBody ProviderRequest request) {
        return providerService.update(id, request);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PROVIDER')")
    @Operation(summary = "Atualizar prestador parcialmente",
            description = "Atualiza apenas os campos enviados no corpo da requisição.",
            operationId = "patchProvider")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Prestador atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Não autenticado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Perfil sem permissão",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Prestador não encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "E-mail já cadastrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ProviderResponse patch(
            @Parameter(description = "ID único do prestador", example = "1", required = true)
            @PathVariable Long id,
            @Valid @RequestBody ProviderPatchRequest request) {
        return providerService.patch(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Excluir prestador",
            description = "Remove um prestador. Disponível apenas para o perfil ADMIN.",
            operationId = "deleteProvider")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Prestador removido com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autenticado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Perfil sem permissão",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Prestador não encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public void delete(
            @Parameter(description = "ID único do prestador", example = "1", required = true)
            @PathVariable Long id) {
        providerService.delete(id);
    }
}
