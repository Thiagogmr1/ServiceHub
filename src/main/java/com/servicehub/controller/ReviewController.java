package com.servicehub.controller;

import com.servicehub.dto.PageResponse;
import com.servicehub.dto.ReviewRequest;
import com.servicehub.dto.ReviewResponse;
import com.servicehub.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/api/v1/service-requests/{id}/reviews")
    public ResponseEntity<ReviewResponse> create(@PathVariable Long id,
                                                 @Valid @RequestBody ReviewRequest request,
                                                 Authentication authentication) {
        ReviewResponse created = reviewService.create(id, request, authentication.getName());
        return ResponseEntity.created(URI.create("/api/v1/reviews/" + created.id())).body(created);
    }

    @GetMapping("/api/v1/services/{id}/reviews")
    public PageResponse<ReviewResponse> listByService(
            @PathVariable Long id,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return reviewService.listByService(id, pageable);
    }

    @GetMapping("/api/v1/reviews/{id}")
    public ReviewResponse get(@PathVariable Long id) {
        return reviewService.get(id);
    }
}