package com.servicehub.service;

import com.servicehub.model.Booking;
import com.servicehub.model.BookingStatus;
import com.servicehub.model.Client;
import com.servicehub.model.Provider;
import com.servicehub.model.ServiceOffering;
import com.servicehub.repository.BookingRepository;
import com.servicehub.repository.ClientRepository;
import com.servicehub.repository.ProviderRepository;
import com.servicehub.repository.ServiceOfferingRepository;
import com.servicehub.util.InputSanitizer;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class CatalogService {

    private static final String BOOKINGS_CREATED_METRIC = "servicehub.bookings.created";

    private final ProviderRepository providerRepository;
    private final ClientRepository clientRepository;
    private final ServiceOfferingRepository serviceOfferingRepository;
    private final BookingRepository bookingRepository;
    private final MeterRegistry meterRegistry;

    public CatalogService(ProviderRepository providerRepository,
                          ClientRepository clientRepository,
                          ServiceOfferingRepository serviceOfferingRepository,
                          BookingRepository bookingRepository,
                          MeterRegistry meterRegistry) {
        this.providerRepository = providerRepository;
        this.clientRepository = clientRepository;
        this.serviceOfferingRepository = serviceOfferingRepository;
        this.bookingRepository = bookingRepository;
        this.meterRegistry = meterRegistry;
    }

    public Provider findProvider(Long id) {
        return providerRepository.findById(id).orElse(null);
    }

    public List<Provider> findProviders(String service) {
        if (service == null || service.isBlank()) {
            return providerRepository.findAll();
        }
        return providerRepository.findByServiceContainingIgnoreCase(service.trim());
    }

    public List<ServiceOffering> findServicesByProvider(Long providerId) {
        return serviceOfferingRepository.findByProviderId(providerId);
    }

    public ServiceOffering createService(Long providerId, String title, Double price) {
        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title é obrigatório");
        }
        if (price == null || price <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "price deve ser maior que zero");
        }

        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Provider não encontrado: " + providerId));

        ServiceOffering offering = new ServiceOffering();
        offering.setProvider(provider);
        offering.setTitle(InputSanitizer.sanitize(title));
        offering.setPrice(BigDecimal.valueOf(price));
        return serviceOfferingRepository.save(offering);
    }

    public Booking bookService(Long serviceId, Long clientId) {
        ServiceOffering offering = serviceOfferingRepository.findById(serviceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Serviço não encontrado: " + serviceId));
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Client não encontrado: " + clientId));

        Booking booking = new Booking();
        booking.setService(offering);
        booking.setClient(client);
        booking.setStatus(BookingStatus.PENDING);
        booking.setCreatedAt(Instant.now());
        Booking saved = bookingRepository.save(booking);
        meterRegistry.counter(BOOKINGS_CREATED_METRIC, "status", saved.getStatus().name()).increment();
        return saved;
    }
}