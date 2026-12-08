package com.servicehub.dto;

import com.servicehub.model.ServiceCategory;
import com.servicehub.model.ServiceItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ServiceItemResponse(
        Long id,
        String title,
        String description,
        BigDecimal price,
        ServiceCategory category,
        boolean active,
        Long providerId,
        String providerName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static ServiceItemResponse from(ServiceItem s) {
        return new ServiceItemResponse(s.getId(), s.getTitle(), s.getDescription(), s.getPrice(),
                s.getCategory(), s.isActive(), s.getProvider().getId(), s.getProvider().getFullName(),
                s.getCreatedAt(), s.getUpdatedAt());
    }
}