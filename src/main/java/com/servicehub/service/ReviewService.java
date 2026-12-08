package com.servicehub.service;

import com.servicehub.dto.PageResponse;
import com.servicehub.dto.ReviewRequest;
import com.servicehub.dto.ReviewResponse;
import com.servicehub.model.Review;
import com.servicehub.model.ServiceRequest;
import com.servicehub.model.ServiceRequestStatus;
import com.servicehub.model.User;
import com.servicehub.repository.ReviewRepository;
import com.servicehub.repository.ServiceItemRepository;
import com.servicehub.repository.ServiceRequestRepository;
import com.servicehub.repository.UserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ServiceRequestRepository requestRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final UserRepository userRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         ServiceRequestRepository requestRepository,
                         ServiceItemRepository serviceItemRepository,
                         UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.requestRepository = requestRepository;
        this.serviceItemRepository = serviceItemRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ReviewResponse create(Long requestId, ReviewRequest body, String email) {
        User actor = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));
        ServiceRequest order = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ordem não encontrada"));

        // RN09: só quem abriu a ordem avalia
        if (!order.getClient().getId().equals(actor.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Só quem contratou o serviço pode avaliar");
        }
        // RN09: só depois de COMPLETED
        if (order.getStatus() != ServiceRequestStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A ordem precisa estar concluída para ser avaliada");
        }
        // RN09: uma única vez
        if (reviewRepository.existsByRequest_Id(requestId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta ordem já foi avaliada");
        }

        Review review = new Review();
        review.setRequest(order);
        review.setReviewer(actor);
        review.setRating(body.rating());
        review.setComment(body.comment());
        return ReviewResponse.from(reviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> listByService(Long serviceId, Pageable pageable) {
        if (!serviceItemRepository.existsById(serviceId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço não encontrado");
        }
        return PageResponse.from(reviewRepository.findByRequest_Service_Id(serviceId, pageable)
                .map(ReviewResponse::from));
    }

    @Transactional(readOnly = true)
    public ReviewResponse get(Long id) {
        return reviewRepository.findById(id)
                .map(ReviewResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Avaliação não encontrada"));
    }
}