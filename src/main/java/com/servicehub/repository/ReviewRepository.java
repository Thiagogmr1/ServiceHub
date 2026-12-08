package com.servicehub.repository;

import com.servicehub.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByRequest_Id(Long requestId);

    Page<Review> findByRequest_Service_Id(Long serviceId, Pageable pageable);
}