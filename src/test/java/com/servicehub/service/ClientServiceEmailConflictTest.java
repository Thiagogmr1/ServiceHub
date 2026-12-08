package com.servicehub.service;

import com.servicehub.dto.ClientPatchRequest;
import com.servicehub.dto.ClientRequest;
import com.servicehub.model.Client;
import com.servicehub.repository.ClientRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientServiceEmailConflictTest {

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ClientService clientService;

    @Test
    @DisplayName("deve retornar 409 quando criar cliente com e-mail já cadastrado")
    void deveRetornar409QuandoCriarComEmailDuplicado() {
        // Arrange
        when(clientRepository.existsByEmail("maria@email.com")).thenReturn(true);

        // Act
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> clientService.create(new ClientRequest("Maria Silva", "maria@email.com", "62999999999")));

        // Assert
        assertEquals(409, ex.getStatusCode().value());
        verify(clientRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve retornar 409 quando atualizar parcialmente para e-mail de outro cliente")
    void deveRetornar409QuandoPatchComEmailDeOutroCliente() {
        // Arrange
        Client existing = new Client();
        existing.setId(1L);
        existing.setName("Maria Silva");
        existing.setEmail("maria@email.com");
        existing.setPhone("62999999999");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(clientRepository.existsByEmailAndIdNot("outro@email.com", 1L)).thenReturn(true);

        // Act
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> clientService.patch(1L, new ClientPatchRequest(null, "outro@email.com", null)));

        // Assert
        assertEquals(409, ex.getStatusCode().value());
        verify(clientRepository, never()).save(any());
    }
}
