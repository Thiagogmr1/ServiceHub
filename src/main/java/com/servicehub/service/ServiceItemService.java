package com.servicehub.service;

import com.servicehub.dto.ServiceItemRequest;
import com.servicehub.dto.ServiceItemResponse;
import com.servicehub.model.ServiceItem;
import com.servicehub.model.User;
import com.servicehub.repository.ServiceItemRepository;
import com.servicehub.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ServiceItemService {

    private final ServiceItemRepository serviceItemRepository;
    private final UserRepository userRepository;

    public ServiceItemService(ServiceItemRepository serviceItemRepository, UserRepository userRepository) {
        this.serviceItemRepository = serviceItemRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ServiceItemResponse create(ServiceItemRequest request, String providerEmail) {
        User provider = userRepository.findByEmail(providerEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));

        ServiceItem item = new ServiceItem();
        item.setTitle(request.title().trim());
        item.setDescription(request.description());
        item.setPrice(request.price());
        item.setCategory(request.category());
        item.setProvider(provider);
        return ServiceItemResponse.from(serviceItemRepository.save(item));
    }
}