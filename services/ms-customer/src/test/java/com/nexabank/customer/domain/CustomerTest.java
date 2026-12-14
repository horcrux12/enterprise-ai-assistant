package com.nexabank.customer.domain;

import com.nexabank.customer.domain.exception.CustomerStateException;
import com.nexabank.customer.domain.exception.CustomerValidationException;
import com.nexabank.customer.domain.model.Customer;
import com.nexabank.customer.domain.model.CustomerId;
import com.nexabank.customer.domain.model.CustomerNumber;
import com.nexabank.customer.domain.model.CustomerStatus;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {
    private static final Instant CREATED = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant LATER = CREATED.plusSeconds(60);
    private final CustomerId id = new CustomerId(UUID.randomUUID());
    private final CustomerNumber number = new CustomerNumber("CUST-0000000001");

    @Test
    void registrationNormalizesNameAndStartsActive() {
        Customer customer = Customer.register(id, number, "  Synthetic Customer  ", CREATED);
        assertAll(() -> assertEquals(id, customer.getId()),
                () -> assertEquals(number, customer.getCustomerNumber()),
                () -> assertEquals("Synthetic Customer", customer.getFullName()),
                () -> assertEquals(CustomerStatus.ACTIVE, customer.getStatus()),
                () -> assertEquals(CREATED, customer.getCreatedAt()),
                () -> assertEquals(CREATED, customer.getUpdatedAt()));
    }

    @Test
    void identifiersRejectInvalidValues() {
        assertThrows(CustomerValidationException.class, () -> new CustomerId(null));
        assertThrows(CustomerValidationException.class, () -> new CustomerNumber(null));
        assertThrows(CustomerValidationException.class, () -> new CustomerNumber("CUST-123"));
        assertThrows(CustomerValidationException.class, () -> new CustomerNumber("CUST-abcdefghij"));
    }

    @Test
    void nameRulesAndRenameProtectState() {
        assertThrows(CustomerValidationException.class, () -> Customer.register(id, number, null, CREATED));
        assertThrows(CustomerValidationException.class, () -> Customer.register(id, number, "  ", CREATED));
        assertThrows(CustomerValidationException.class, () -> Customer.register(id, number, "x".repeat(151), CREATED));
        Customer customer = Customer.register(id, number, "Initial", CREATED);
        customer.rename("  Renamed  ", LATER);
        assertEquals("Renamed", customer.getFullName());
        assertEquals(LATER, customer.getUpdatedAt());
        assertThrows(CustomerValidationException.class, () -> customer.rename(" ", LATER));
        assertEquals("Renamed", customer.getFullName());
        assertEquals(number, customer.getCustomerNumber());
        assertEquals(id, customer.getId());
    }

    @Test
    void lifecycleRejectsRepeatedTransitions() {
        Customer customer = Customer.register(id, number, "Synthetic", CREATED);
        customer.deactivate(LATER);
        assertEquals(CustomerStatus.INACTIVE, customer.getStatus());
        assertThrows(CustomerStateException.class, () -> customer.deactivate(LATER));
        customer.reactivate(LATER.plusSeconds(1));
        assertEquals(CustomerStatus.ACTIVE, customer.getStatus());
        assertThrows(CustomerStateException.class, () -> customer.reactivate(LATER));
    }

    @Test
    void restorationRetainsTechnicalVersionAndRejectsInvalidState() {
        Customer restored = Customer.restore(id, number, "Synthetic", CustomerStatus.INACTIVE, CREATED, LATER, 7);
        assertEquals(7, restored.getVersion());
        assertEquals(CustomerStatus.INACTIVE, restored.getStatus());
        assertThrows(CustomerValidationException.class,
                () -> Customer.restore(id, number, "Synthetic", CustomerStatus.ACTIVE, LATER, CREATED, 0));
        assertThrows(CustomerValidationException.class,
                () -> Customer.restore(id, number, "Synthetic", CustomerStatus.ACTIVE, CREATED, LATER, -1));
    }
}
