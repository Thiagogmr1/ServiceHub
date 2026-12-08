package com.servicehub.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record ServiceRequestCreateRequest(
        @NotNull(message = "serviceId é obrigatório")
        @Positive(message = "serviceId deve ser positivo")
        Long serviceId,

        @Future(message = "scheduledAt deve estar no futuro")
        LocalDateTime scheduledAt,

        @Size(max = 1000, message = "notes deve ter até 1000 caracteres")
        String notes) {
}