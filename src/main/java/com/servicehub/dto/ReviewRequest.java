package com.servicehub.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
        @NotNull(message = "rating é obrigatório")
        @Min(value = 1, message = "rating deve ser de 1 a 5")
        @Max(value = 5, message = "rating deve ser de 1 a 5")
        Integer rating,

        @Size(max = 1000, message = "comment deve ter até 1000 caracteres")
        String comment) {
}