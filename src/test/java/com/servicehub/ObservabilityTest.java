package com.servicehub;

import com.jayway.jsonpath.JsonPath;
import com.servicehub.model.Client;
import com.servicehub.model.Provider;
import com.servicehub.model.ServiceOffering;
import com.servicehub.repository.ClientRepository;
import com.servicehub.repository.ProviderRepository;
import com.servicehub.service.CatalogService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureObservability
@ActiveProfiles("test")
class ObservabilityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ProviderRepository providerRepository;

    @Autowired
    private CatalogService catalogService;

    private String loginAsAdmin() throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@servicehub.com\",\"password\":\"Admin123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(body, "$.token");
    }

    @Test
    void actuatorHealthIsPublicAndReturnsRequestIdHeader() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Request-Id", notNullValue()));
    }

    @Test
    void validRequestIdIsEchoedAndInvalidIsReplaced() throws Exception {
        mockMvc.perform(get("/api/status").header("X-Request-Id", "req-abc_123.45"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Request-Id", "req-abc_123.45"));

        String invalid = "bad header value";
        mockMvc.perform(get("/api/status").header("X-Request-Id", invalid))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Request-Id", not(invalid)));
    }

    @Test
    void actuatorPrometheusRequiresAdminAndExposesBookingMetric() throws Exception {
        mockMvc.perform(get("/actuator/prometheus"))
                .andExpect(status().isUnauthorized());

        Client client = new Client();
        client.setName("Cliente Metrica");
        client.setEmail("metrica-" + UUID.randomUUID() + "@servicehub.com");
        client.setPhone("62999990000");
        client = clientRepository.save(client);

        Provider provider = new Provider();
        provider.setName("Prestador Metrica");
        provider.setEmail("prov-" + UUID.randomUUID() + "@servicehub.com");
        provider.setPhone("62988880000");
        provider.setService("Eletricista");
        provider = providerRepository.save(provider);

        ServiceOffering offering = catalogService.createService(provider.getId(), "Instalação", 150.0);
        catalogService.bookService(offering.getId(), client.getId());

        String auth = loginAsAdmin();
        mockMvc.perform(get("/actuator/prometheus").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("servicehub_bookings_created_total")));
    }
}
