package com.nexabank.transaction.infrastructure.client;

import com.nexabank.transaction.application.dto.result.AccountSnapshot;
import com.nexabank.transaction.application.exception.AccountServiceUnavailableException;
import com.nexabank.transaction.application.port.out.AccountLookupPort;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class RestClientAccountLookupAdapter implements AccountLookupPort {
    private final RestClient restClient;

    @Autowired
    public RestClientAccountLookupAdapter(
            RestClient.Builder builder,
            @Value("${nexa.account-service.base-url:http://127.0.0.1:8082}") String baseUrl,
            @Value("${nexa.account-service.connect-timeout:2s}") Duration connectTimeout,
            @Value("${nexa.account-service.read-timeout:3s}") Duration readTimeout) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);
        this.restClient = builder.baseUrl(baseUrl).requestFactory(requestFactory).build();
    }

    RestClientAccountLookupAdapter(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public Optional<AccountSnapshot> findById(UUID accountId) {
        try {
            return restClient.get()
                    .uri("/api/v1/accounts/{id}", accountId)
                    .exchange((request, response) -> {
                        if (response.getStatusCode().is2xxSuccessful()) {
                            AccountApiEnvelope envelope = response.bodyTo(AccountApiEnvelope.class);
                            if (envelope == null || envelope.data() == null) {
                                throw new AccountServiceUnavailableException();
                            }
                            AccountPayload data = envelope.data();
                            return Optional.of(new AccountSnapshot(
                                    data.id(), data.customerId(), data.currency(), data.status()));
                        }
                        if (response.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
                            return Optional.empty();
                        }
                        throw new AccountServiceUnavailableException();
                    });
        } catch (AccountServiceUnavailableException ex) {
            throw ex;
        } catch (RestClientException ex) {
            throw new AccountServiceUnavailableException();
        }
    }

    private record AccountApiEnvelope(boolean success, AccountPayload data) {}

    private record AccountPayload(UUID id, UUID customerId, String currency, String status) {}
}
