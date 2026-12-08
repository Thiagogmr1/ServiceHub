package com.servicehub.controller;

import com.servicehub.dto.ServiceRequestCreateRequest;
import com.servicehub.dto.ServiceRequestResponse;
import com.servicehub.dto.ServiceRequestStatusRequest;
import com.servicehub.service.ServiceRequestService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/service-requests")
public class ServiceRequestController {

    private final ServiceRequestService requestService;

    public ServiceRequestController(ServiceRequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENT','PROVIDER')")
    public ResponseEntity<ServiceRequestResponse> create(@Valid @RequestBody ServiceRequestCreateRequest request,
                                                         Authentication authentication) {
        ServiceRequestResponse created = requestService.create(request, authentication.getName());
        return ResponseEntity.created(URI.create("/api/v1/service-requests/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public ServiceRequestResponse get(@PathVariable Long id, Authentication authentication) {
        return requestService.get(id, authentication.getName());
    }

    @PatchMapping("/{id}/status")
    public ServiceRequestResponse updateStatus(@PathVariable Long id,
                                               @Valid @RequestBody ServiceRequestStatusRequest request,
                                               Authentication authentication) {
        return requestService.updateStatus(id, request.status(), authentication.getName());
    }
}