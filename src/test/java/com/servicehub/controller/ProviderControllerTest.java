package com.servicehub.controller;

import com.servicehub.dto.ProviderResponse;
import com.servicehub.security.CustomUserDetailsService;
import com.servicehub.security.JwtService;
import com.servicehub.service.ProviderService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProviderController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProviderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProviderService providerService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    @Test
    @DisplayName("deve retornar 200 ao buscar prestador existente")
    void deveRetornar200QuandoPrestadorExiste() throws Exception {
        when(providerService.findById(1L))
                .thenReturn(new ProviderResponse(1L, "João", "joao@email.com", "62999999999", "Eletricista"));

        mockMvc.perform(get("/api/providers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("Eletricista"));
    }

    @Test
    @DisplayName("deve retornar 404 quando prestador não existe")
    void deveRetornar404QuandoPrestadorNaoExiste() throws Exception {
        when(providerService.findById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider 99 not found"));

        mockMvc.perform(get("/api/providers/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("deve retornar 201 com header Location ao criar prestador")
    void deveRetornar201ComLocationQuandoCriaPrestador() throws Exception {
        when(providerService.create(any()))
                .thenReturn(new ProviderResponse(7L, "João", "joao@email.com", "62999999999", "Eletricista"));

        mockMvc.perform(post("/api/providers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"João","email":"joao@email.com","phone":"62999999999","service":"Eletricista"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/api/providers/7")))
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    @DisplayName("deve retornar 400 com erros por campo quando dados são inválidos")
    void deveRetornar400QuandoDadosInvalidos() throws Exception {
        mockMvc.perform(post("/api/providers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","email":"invalido","phone":"","service":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    @DisplayName("deve retornar 400 quando o id não é numérico")
    void deveRetornar400QuandoIdNaoNumerico() throws Exception {
        mockMvc.perform(get("/api/providers/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
