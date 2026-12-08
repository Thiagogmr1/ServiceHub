package com.servicehub.dto;

import com.servicehub.model.ServiceRequestStatus;
import jakarta.validation.constraints.NotNull;

public record ServiceRequestStatusRequest(
        @NotNull(message = "status é obrigatório")
        ServiceRequestStatus status) {
}