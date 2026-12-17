package com.nexabank.account.infrastructure.client;

import com.nexabank.account.application.exception.CustomerServiceUnavailableException;
import com.nexabank.account.application.port.out.CustomerLookupPort;
import java.time.Duration;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class RestClientCustomerLookupAdapter implements CustomerLookupPort {
    private final RestClient restClient;

    @Autowired
    public RestClientCustomerLookupAdapter(
            RestClient.Builder builder,
            @Value("${nexa.customer-service.base-url:http://127.0.0.1:8081}") String baseUrl,
            @Value("${nexa.customer-service.connect-timeout:2s}") Duration connectTimeout,
            @Value("${nexa.customer-service.read-timeout:3s}") Duration readTimeout) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);
        this.restClient = builder.baseUrl(baseUrl).requestFactory(requestFactory).build();
    }

    RestClientCustomerLookupAdapter(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public boolean exists(UUID customerId) {
        try {
            return Boolean.TRUE.equals(restClient.get()
                    .uri("/api/v1/customers/{id}", customerId)
                    .exchange((request, response) -> {
                        if (response.getStatusCode().is2xxSuccessful()) {
                            return true;
                        }
                        if (response.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
                            return false;
                        }
                        throw new CustomerServiceUnavailableException();
                    }));
        } catch (CustomerServiceUnavailableException ex) {
            throw ex;
        } catch (RestClientException ex) {
            throw new CustomerServiceUnavailableException();
        }
    }
}
