package com.servicehub.service;

import com.servicehub.dto.ServiceRequestCreateRequest;
import com.servicehub.dto.ServiceRequestResponse;
import com.servicehub.model.Role;
import com.servicehub.model.ServiceItem;
import com.servicehub.model.ServiceRequest;
import com.servicehub.model.ServiceRequestStatus;
import com.servicehub.model.User;
import com.servicehub.repository.ServiceItemRepository;
import com.servicehub.repository.ServiceRequestRepository;
import com.servicehub.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Set;

import static com.servicehub.model.ServiceRequestStatus.*;

@Service
public class ServiceRequestService {

    // Máquina de estados do Mapa (seção 4)
    private static final Map<ServiceRequestStatus, Set<ServiceRequestStatus>> ALLOWED = Map.of(
            PENDING, Set.of(ACCEPTED, CANCELLED),
            ACCEPTED, Set.of(IN_PROGRESS, CANCELLED),
            IN_PROGRESS, Set.of(COMPLETED),
            COMPLETED, Set.of(),
            CANCELLED, Set.of());

    private final ServiceRequestRepository requestRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final UserRepository userRepository;

    public ServiceRequestService(ServiceRequestRepository requestRepository,
                                 ServiceItemRepository serviceItemRepository,
                                 UserRepository userRepository) {
        this.requestRepository = requestRepository;
        this.serviceItemRepository = serviceItemRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ServiceRequestResponse create(ServiceRequestCreateRequest request, String email) {
        User client = findUser(email);
        ServiceItem service = serviceItemRepository.findById(request.serviceId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço não encontrado"));

        if (!service.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Serviço inativo");
        }
        if (service.getProvider().getId().equals(client.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Não é possível contratar o próprio serviço");
        }

        ServiceRequest order = new ServiceRequest();
        order.setService(service);
        order.setClient(client);
        order.setStatus(PENDING);
        order.setScheduledAt(request.scheduledAt());
        order.setNotes(request.notes());
        order.setTotalPrice(service.getPrice()); // RN07: preço congelado
        return ServiceRequestResponse.from(requestRepository.save(order));
    }

    @Transactional(readOnly = true)
    public ServiceRequestResponse get(Long id, String email) {
        User actor = findUser(email);
        ServiceRequest order = findOrder(id);
        if (!isAdmin(actor) && !isClient(order, actor) && !isProvider(order, actor)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Sem permissão para ver esta ordem");
        }
        return ServiceRequestResponse.from(order);
    }

    @Transactional
    public ServiceRequestResponse updateStatus(Long id, ServiceRequestStatus target, String email) {
        User actor = findUser(email);
        ServiceRequest order = findOrder(id);

        boolean admin = isAdmin(actor);
        boolean client = isClient(order, actor);
        boolean provider = isProvider(order, actor);

        // 1) quem não tem relação com a ordem recebe 403 antes de avaliar a transição
        if (!admin && !client && !provider) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Sem permissão para alterar esta ordem");
        }

        // 2) transição válida? senão 409
        ServiceRequestStatus current = order.getStatus();
        if (!ALLOWED.get(current).contains(target)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Não é possível mudar de " + current + " para " + target + ".");
        }

        // 3) quem pode executar: cancelar = cliente ou prestador; o resto = só prestador (ou ADMIN)
        boolean allowedToDoIt = admin || provider || (client && target == CANCELLED);
        if (!allowedToDoIt) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Sem permissão para esta mudança de status");
        }

        order.setStatus(target);
        return ServiceRequestResponse.from(requestRepository.save(order));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));
    }

    private ServiceRequest findOrder(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ordem não encontrada"));
    }

    private boolean isAdmin(User u) {
        return u.getRole() == Role.ADMIN;
    }

    private boolean isClient(ServiceRequest o, User u) {
        return o.getClient().getId().equals(u.getId());
    }

    private boolean isProvider(ServiceRequest o, User u) {
        return o.getService().getProvider().getId().equals(u.getId());
    }
}