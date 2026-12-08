package com.servicehub.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageResponse<T>(List<T> content, PageInfo page) {

    public record PageInfo(int size, int number, long totalElements, int totalPages) {
    }

    public static <T> PageResponse<T> from(Page<T> p) {
        return new PageResponse<>(p.getContent(),
                new PageInfo(p.getSize(), p.getNumber(), p.getTotalElements(), p.getTotalPages()));
    }
}