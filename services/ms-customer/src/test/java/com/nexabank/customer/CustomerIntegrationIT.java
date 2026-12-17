package com.nexabank.customer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexabank.customer.application.dto.command.RegisterCustomerCommand;
import com.nexabank.customer.application.dto.command.UpdateCustomerCommand;
import com.nexabank.customer.application.exception.ConcurrentCustomerModificationException;
import com.nexabank.customer.application.exception.CustomerNumberConflictException;
import com.nexabank.customer.application.port.in.CustomerUseCases;
import com.nexabank.customer.application.port.out.CustomerNumberGenerator;
import com.nexabank.customer.application.port.out.CustomerRepository;
import com.nexabank.customer.domain.model.Customer;
import com.nexabank.customer.domain.model.CustomerId;
import com.nexabank.customer.domain.model.CustomerStatus;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = CustomerApplication.class)
@AutoConfigureMockMvc
@Testcontainers
@TestPropertySource(properties = "CUSTOMER_DB_PASSWORD=isolated-test-only")
class CustomerIntegrationIT {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired CustomerUseCases useCases;
    @Autowired CustomerRepository repository;
    @Autowired CustomerNumberGenerator generator;
    @Autowired PlatformTransactionManager transactionManager;

    @Test
    void apiRegistrationRetrievalUpdateAndLifecycle() throws Exception {
        var created = mvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"  Synthetic Customer  \"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.fullName").value("Synthetic Customer"))
                .andReturn();
        JsonNode data = mapper.readTree(created.getResponse().getContentAsString()).get("data");
        String id = data.get("id").asText();
        String number = data.get("customerNumber").asText();
        String etag = created.getResponse().getHeader("ETag");
        assertTrue(created.getResponse().getHeader("Location").endsWith("/api/v1/customers/" + id));
        assertNotNull(etag);

        mvc.perform(get("/api/v1/customers/{id}", id))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.customerNumber").value(number));
        mvc.perform(get("/api/v1/customers/by-number/{number}", number))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value(id));

        var updated = mvc.perform(patch("/api/v1/customers/{id}", id).header("If-Match", etag)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"fullName\":\"Renamed Synthetic\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.fullName").value("Renamed Synthetic"))
                .andReturn();
        mvc.perform(patch("/api/v1/customers/{id}", id).header("If-Match", etag)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"fullName\":\"Stale\"}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("CONCURRENT_MODIFICATION"));
        String updatedEtag = updated.getResponse().getHeader("ETag");
        var deactivated = mvc.perform(post("/api/v1/customers/{id}/deactivate", id).header("If-Match", updatedEtag))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("INACTIVE"))
                .andReturn();
        mvc.perform(post("/api/v1/customers/{id}/deactivate", id)
                        .header("If-Match", deactivated.getResponse().getHeader("ETag")))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("CUSTOMER_STATE_CONFLICT"));
        mvc.perform(post("/api/v1/customers/{id}/reactivate", id)
                        .header("If-Match", deactivated.getResponse().getHeader("ETag")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    void apiPaginationValidationAndNotFound() throws Exception {
        String uniqueName = "Synthetic " + UUID.randomUUID();
        useCases.register(new RegisterCustomerCommand(uniqueName));
        mvc.perform(get("/api/v1/customers").param("page", "0").param("size", "1")
                        .param("sort", "createdAt,desc").param("fullName", uniqueName))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.customers.length()").value(1))
                .andExpect(jsonPath("$.data.pagination.totalElements").value(1));
        mvc.perform(get("/api/v1/customers").param("size", "101"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(get("/api/v1/customers").param("sort", "id;drop table customers,desc"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/customers").param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/customers/not-a-uuid")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/customers/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("CUSTOMER_NOT_FOUND"));
        mvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\" \"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.data.fullName").exists());
        mvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void tiedNamesUseAscendingIdAcrossPages() throws Exception {
        String name = "Synthetic tie " + UUID.randomUUID();
        var first = useCases.register(new RegisterCustomerCommand(name));
        var second = useCases.register(new RegisterCustomerCommand(name));
        var ids = java.util.stream.Stream.of(first.id().toString(), second.id().toString()).sorted().toList();
        for (int page = 0; page < ids.size(); page++) {
            mvc.perform(get("/api/v1/customers").param("fullName", name).param("status", "ACTIVE")
                            .param("sort", "fullName,desc").param("size", "1").param("page", Integer.toString(page)))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.data.customers[0].id").value(ids.get(page)))
                    .andExpect(jsonPath("$.data.pagination.totalElements").value(2));
        }
    }

    @Test
    void healthAndOpenApiAreAvailableLocally() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/customers'].post").exists())
                .andExpect(jsonPath("$.paths['/api/v1/customers'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/customers/{id}'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/customers/{id}'].patch").exists())
                .andExpect(jsonPath("$.paths['/api/v1/customers/by-number/{customerNumber}'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/customers/{id}/deactivate'].post").exists())
                .andExpect(jsonPath("$.paths['/api/v1/customers/{id}/reactivate'].post").exists())
                .andExpect(jsonPath("$.components.schemas.CustomerResponse.properties.id.format").value("uuid"))
                .andExpect(jsonPath("$.components.schemas.CustomerResponse.properties.version.format").value("int64"))
                .andExpect(jsonPath("$.components.schemas.CustomerListResponse.properties.customers.type").value("array"))
                .andExpect(jsonPath("$.components.schemas.PaginationResponse.properties.totalElements.type").value("integer"));
    }

    @Test
    void sequenceAndConcurrentRegistrationProduceUniqueNumbers() throws Exception {
        int count = 8;
        var start = new CountDownLatch(1);
        var executor = Executors.newFixedThreadPool(count);
        try {
            List<Future<String>> futures = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                futures.add(executor.submit(() -> {
                    assertTrue(start.await(10, TimeUnit.SECONDS));
                    return useCases.register(new RegisterCustomerCommand("Synthetic Concurrent")).customerNumber();
                }));
            }
            start.countDown();
            var numbers = new HashSet<String>();
            for (var future : futures) numbers.add(future.get(60, TimeUnit.SECONDS));
            assertEquals(count, numbers.size());
            for (String number : numbers) {
                assertEquals(number, useCases.getByNumber(number).customerNumber());
            }
            assertTrue(numbers.stream().allMatch(value -> value.matches("CUST-[0-9]{10}")));
        } finally {
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }
    }

    @Test
    void duplicateNumberIsRejectedAndFailedTransactionRollsBack() {
        var template = new TransactionTemplate(transactionManager);
        var number = generator.next();
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        Customer first = Customer.register(new CustomerId(UUID.randomUUID()), number, "Synthetic One", now);
        template.execute(status -> repository.create(first));
        Customer duplicate = Customer.register(new CustomerId(UUID.randomUUID()), number, "Synthetic Two", now);
        assertThrows(CustomerNumberConflictException.class,
                () -> template.execute(status -> repository.create(duplicate)));

        var rollbackId = new CustomerId(UUID.randomUUID());
        Customer rollback = Customer.register(rollbackId, generator.next(), "Synthetic Rollback", now);
        assertThrows(IllegalStateException.class, () -> template.execute(status -> {
            repository.create(rollback);
            throw new IllegalStateException("Force rollback");
        }));
        assertTrue(repository.findById(rollbackId).isEmpty());
    }

    @Test
    void concurrentUpdatesRejectStaleVersionWithoutLostUpdate() throws Exception {
        var original = useCases.register(new RegisterCustomerCommand("Synthetic Original"));
        var bothRead = new CountDownLatch(2);
        var transaction = new TransactionTemplate(transactionManager);
        var executor = Executors.newFixedThreadPool(2);
        try {
            List<Future<Boolean>> futures = new ArrayList<>();
            for (String name : List.of("Synthetic First", "Synthetic Second")) {
                futures.add(executor.submit(() -> {
                    try {
                        transaction.executeWithoutResult(status -> {
                            var snapshot = useCases.getById(original.id());
                            bothRead.countDown();
                            try {
                                assertTrue(bothRead.await(10, TimeUnit.SECONDS), "Both transactions must read before writing");
                            } catch (InterruptedException ex) {
                                Thread.currentThread().interrupt();
                                throw new IllegalStateException(ex);
                            }
                            useCases.update(new UpdateCustomerCommand(original.id(), name, snapshot.version()));
                        });
                        return true;
                    } catch (ConcurrentCustomerModificationException | OptimisticLockingFailureException ex) {
                        return false;
                    }
                }));
            }
            int successes = 0;
            for (var future : futures) if (future.get(60, TimeUnit.SECONDS)) successes++;
            assertEquals(1, successes);
            var persisted = useCases.getById(original.id());
            assertEquals(1, persisted.version());
            assertTrue(List.of("Synthetic First", "Synthetic Second").contains(persisted.fullName()));
        } finally {
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }
    }
}
