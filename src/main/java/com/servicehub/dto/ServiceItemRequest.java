package com.servicehub.dto;

import com.servicehub.model.ServiceCategory;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ServiceItemRequest(
        @NotBlank(message = "title é obrigatório")
        @Size(min = 3, max = 150, message = "title deve ter entre 3 e 150 caracteres")
        String title,

        @Size(max = 2000, message = "description deve ter até 2000 caracteres")
        String description,

        @NotNull(message = "price é obrigatório")
        @DecimalMin(value = "0.01", message = "price deve ser maior que 0")
        @DecimalMax(value = "99999999.99", message = "price acima do máximo permitido")
        BigDecimal price,

        @NotNull(message = "category é obrigatória")
        ServiceCategory category) {
}