package com.servicehub.repository;

import com.servicehub.model.Provider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProviderRepository extends JpaRepository<Provider, Long> {

    List<Provider> findByServiceContainingIgnoreCase(String service);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);
}
