package com.nexabank.account.infrastructure.client;

import com.nexabank.account.application.exception.CustomerServiceUnavailableException;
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

class RestClientCustomerLookupAdapterTest {
    @Test
    void maps200And404And503AndTransportFailures() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://127.0.0.1:8081");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        var adapter = new RestClientCustomerLookupAdapter(builder.build());

        UUID okId = UUID.randomUUID();
        UUID missingId = UUID.randomUUID();
        UUID errorId = UUID.randomUUID();
        UUID timeoutId = UUID.randomUUID();

        server.expect(requestTo("http://127.0.0.1:8081/api/v1/customers/" + okId))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"success\":true}", MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://127.0.0.1:8081/api/v1/customers/" + missingId))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));
        server.expect(requestTo("http://127.0.0.1:8081/api/v1/customers/" + errorId))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));
        server.expect(requestTo("http://127.0.0.1:8081/api/v1/customers/" + timeoutId))
                .andExpect(method(HttpMethod.GET))
                .andRespond(request -> {
                    throw new ResourceAccessException("timed out", new IOException("timeout"));
                });

        assertTrue(adapter.exists(okId));
        assertFalse(adapter.exists(missingId));
        assertThrows(CustomerServiceUnavailableException.class, () -> adapter.exists(errorId));
        assertThrows(CustomerServiceUnavailableException.class, () -> adapter.exists(timeoutId));
        server.verify();
    }

    @Test
    void enforcesBoundedReadTimeoutWithoutRetrying() throws Exception {
        AtomicInteger attempts = new AtomicInteger();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/v1/customers/", exchange -> {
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
            var adapter = new RestClientCustomerLookupAdapter(
                    RestClient.builder(), baseUrl, Duration.ofMillis(200), Duration.ofMillis(50));
            assertThrows(CustomerServiceUnavailableException.class, () -> adapter.exists(UUID.randomUUID()));
            assertEquals(1, attempts.get());
        } finally {
            server.stop(0);
        }
    }
}
