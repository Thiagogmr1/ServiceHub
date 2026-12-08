package com.servicehub.controller;

import com.servicehub.dto.ServiceItemRequest;
import com.servicehub.dto.ServiceItemResponse;
import com.servicehub.service.ServiceItemService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/services")
public class ServiceItemController {

    private final ServiceItemService serviceItemService;

    public ServiceItemController(ServiceItemService serviceItemService) {
        this.serviceItemService = serviceItemService;
    }

    @PostMapping
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ServiceItemResponse> create(@Valid @RequestBody ServiceItemRequest request,
                                                      Authentication authentication) {
        ServiceItemResponse created = serviceItemService.create(request, authentication.getName());
        return ResponseEntity.created(URI.create("/api/v1/services/" + created.id())).body(created);
    }
}