package com.nexabank.customer.domain.model;

import com.nexabank.customer.domain.exception.CustomerStateException;
import com.nexabank.customer.domain.exception.CustomerValidationException;
import java.time.Instant;
import lombok.Getter;

@Getter
public final class Customer {
    private final CustomerId id;
    private final CustomerNumber customerNumber;
    private String fullName;
    private CustomerStatus status;
    private final Instant createdAt;
    private Instant updatedAt;
    private final long version;

    private Customer(CustomerId id, CustomerNumber customerNumber, String fullName,
                     CustomerStatus status, Instant createdAt, Instant updatedAt, long version) {
        if (id == null || customerNumber == null || status == null || createdAt == null || updatedAt == null
                || updatedAt.isBefore(createdAt) || version < 0) {
            throw new CustomerValidationException("Invalid customer state");
        }
        this.id = id;
        this.customerNumber = customerNumber;
        this.fullName = normalizeName(fullName);
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.version = version;
    }

    public static Customer register(CustomerId id, CustomerNumber number, String fullName, Instant now) {
        return new Customer(id, number, fullName, CustomerStatus.ACTIVE, now, now, 0);
    }

    public static Customer restore(CustomerId id, CustomerNumber number, String fullName,
                                   CustomerStatus status, Instant createdAt, Instant updatedAt, long version) {
        return new Customer(id, number, fullName, status, createdAt, updatedAt, version);
    }

    public void rename(String newName, Instant now) {
        String normalized = normalizeName(newName);
        Instant changeTime = validChangeTime(now);
        this.fullName = normalized;
        this.updatedAt = changeTime;
    }

    public void deactivate(Instant now) {
        if (status == CustomerStatus.INACTIVE) throw new CustomerStateException("Customer is already inactive");
        Instant changeTime = validChangeTime(now);
        status = CustomerStatus.INACTIVE;
        updatedAt = changeTime;
    }

    public void reactivate(Instant now) {
        if (status == CustomerStatus.ACTIVE) throw new CustomerStateException("Customer is already active");
        Instant changeTime = validChangeTime(now);
        status = CustomerStatus.ACTIVE;
        updatedAt = changeTime;
    }

    private Instant validChangeTime(Instant now) {
        if (now == null || now.isBefore(createdAt)) throw new CustomerValidationException("Invalid update time");
        return now;
    }

    private static String normalizeName(String name) {
        if (name == null || name.isBlank()) throw new CustomerValidationException("Full name is required");
        String value = name.strip();
        if (value.length() > 150) throw new CustomerValidationException("Full name must be at most 150 characters");
        return value;
    }
}
