package com.servicehub.controller;

import com.servicehub.model.Booking;
import com.servicehub.model.Provider;
import com.servicehub.model.ServiceOffering;
import com.servicehub.service.CatalogService;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Endpoint alternativo em GraphQL (POST /graphql) para funcionalidades já expostas via REST.
 * Exige o mesmo token JWT (header Authorization: Bearer ...) das demais rotas.
 */
@Controller
public class CatalogGraphQLController {

    private final CatalogService catalogService;

    public CatalogGraphQLController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @QueryMapping
    public Provider provider(@Argument Long id) {
        return catalogService.findProvider(id);
    }

    @QueryMapping
    public List<Provider> providers(@Argument String service) {
        return catalogService.findProviders(service);
    }

    @QueryMapping
    public List<ServiceOffering> servicesByProvider(@Argument Long providerId) {
        return catalogService.findServicesByProvider(providerId);
    }

    @SchemaMapping(typeName = "Provider", field = "services")
    public List<ServiceOffering> services(Provider provider) {
        return catalogService.findServicesByProvider(provider.getId());
    }

    @MutationMapping
    @PreAuthorize("hasAnyRole('ADMIN','CLIENT')")
    public Booking bookService(@Argument Long serviceId, @Argument Long clientId) {
        return catalogService.bookService(serviceId, clientId);
    }

    @GraphQlExceptionHandler
    public GraphQLError handleStatus(ResponseStatusException ex) {
        ErrorType type = ex.getStatusCode().value() == HttpStatus.NOT_FOUND.value()
                ? ErrorType.NOT_FOUND
                : ErrorType.BAD_REQUEST;
        return GraphqlErrorBuilder.newError().errorType(type).message(ex.getReason()).build();
    }
}
