package com.nexabank.transaction.infrastructure.client;

import com.nexabank.transaction.application.exception.AccountServiceUnavailableException;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class RestClientAccountLookupAdapterTest {
    @Test
    void maps200And404And503AndTransportFailures() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://127.0.0.1:8082");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        var adapter = new RestClientAccountLookupAdapter(builder.build());

        UUID okId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        UUID missingId = UUID.randomUUID();
        UUID errorId = UUID.randomUUID();
        UUID timeoutId = UUID.randomUUID();

        String okBody = "{\"success\":true,\"data\":{\"id\":\"" + okId
                + "\",\"customerId\":\"" + customerId + "\",\"currency\":\"USD\",\"status\":\"OPEN\"}}";

        server.expect(requestTo("http://127.0.0.1:8082/api/v1/accounts/" + okId))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(okBody, MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://127.0.0.1:8082/api/v1/accounts/" + missingId))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));
        server.expect(requestTo("http://127.0.0.1:8082/api/v1/accounts/" + errorId))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));
        server.expect(requestTo("http://127.0.0.1:8082/api/v1/accounts/" + timeoutId))
                .andExpect(method(HttpMethod.GET))
                .andRespond(request -> {
                    throw new ResourceAccessException("timed out", new IOException("timeout"));
                });

        var found = adapter.findById(okId);
        assertTrue(found.isPresent());
        assertEquals(customerId, found.get().customerId());
        assertEquals("USD", found.get().currency());
        assertTrue(adapter.findById(missingId).isEmpty());
        assertThrows(AccountServiceUnavailableException.class, () -> adapter.findById(errorId));
        assertThrows(AccountServiceUnavailableException.class, () -> adapter.findById(timeoutId));
        server.verify();
    }

    @Test
    void enforcesBoundedReadTimeoutWithoutRetrying() throws Exception {
        AtomicInteger attempts = new AtomicInteger();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/v1/accounts/", exchange -> {
            attempts.incrementAndGet();
            try {
                Thread.sleep(250);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
            byte[] body = "{}".getBytes();
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        try {
            String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
            var adapter = new RestClientAccountLookupAdapter(
                    RestClient.builder(), baseUrl, Duration.ofMillis(200), Duration.ofMillis(50));
            assertThrows(AccountServiceUnavailableException.class, () -> adapter.findById(UUID.randomUUID()));
            assertEquals(1, attempts.get());
        } finally {
            server.stop(0);
        }
    }
}
