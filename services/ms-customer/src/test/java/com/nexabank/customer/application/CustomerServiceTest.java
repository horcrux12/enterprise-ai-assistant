package com.nexabank.customer.application;

import com.nexabank.customer.application.dto.command.ChangeCustomerStatusCommand;
import com.nexabank.customer.application.dto.command.RegisterCustomerCommand;
import com.nexabank.customer.application.dto.command.UpdateCustomerCommand;
import com.nexabank.customer.application.dto.query.CustomerSort;
import com.nexabank.customer.application.dto.query.ListCustomersQuery;
import com.nexabank.customer.application.dto.result.PageResult;
import com.nexabank.customer.application.exception.ConcurrentCustomerModificationException;
import com.nexabank.customer.application.exception.CustomerNotFoundException;
import com.nexabank.customer.application.port.out.CustomerNumberGenerator;
import com.nexabank.customer.application.port.out.CustomerRepository;
import com.nexabank.customer.application.service.CustomerService;
import com.nexabank.customer.domain.exception.CustomerStateException;
import com.nexabank.customer.domain.model.Customer;
import com.nexabank.customer.domain.model.CustomerId;
import com.nexabank.customer.domain.model.CustomerNumber;
import com.nexabank.customer.domain.model.CustomerStatus;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CustomerServiceTest {
    private static final Instant NOW = Instant.parse("2026-02-01T00:00:00Z");
    private final CustomerRepository repository = mock(CustomerRepository.class);
    private final CustomerNumberGenerator generator = mock(CustomerNumberGenerator.class);
    private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
    private final CustomerService service = new CustomerService(repository, generator, clock);
    private final UUID id = UUID.randomUUID();
    private final CustomerNumber number = new CustomerNumber("CUST-0000000001");

    @BeforeEach
    void setup() {
        when(repository.create(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(repository.update(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void registerUsesGeneratorAndClock() {
        when(generator.next()).thenReturn(number);
        var result = service.register(new RegisterCustomerCommand(" Synthetic Customer "));
        assertEquals(number.value(), result.customerNumber());
        assertEquals("Synthetic Customer", result.fullName());
        assertEquals(NOW, result.createdAt());
        assertEquals(CustomerStatus.ACTIVE, result.status());
        verify(repository).create(any(Customer.class));
    }

    @Test
    void getByIdMapsCustomerAndNotFound() {
        when(repository.findById(new CustomerId(id))).thenReturn(Optional.of(active()));
        assertEquals(id, service.getById(id).id());
        when(repository.findById(new CustomerId(id))).thenReturn(Optional.empty());
        assertThrows(CustomerNotFoundException.class, () -> service.getById(id));
    }

    @Test
    void getByNumberMapsCustomerAndNotFound() {
        when(repository.findByNumber(number)).thenReturn(Optional.of(active()));
        assertEquals(id, service.getByNumber(number.value()).id());
        when(repository.findByNumber(number)).thenReturn(Optional.empty());
        assertThrows(CustomerNotFoundException.class, () -> service.getByNumber(number.value()));
    }

    @Test
    void listMapsPaginationAndResults() {
        var query = new ListCustomersQuery(1, 20, CustomerSort.CREATED_AT, true, null, null, null);
        when(repository.list(query)).thenReturn(new PageResult<>(List.of(active()), 25, 1, 20));
        var result = service.list(query);
        assertEquals(1, result.customers().size());
        assertEquals(2, result.pagination().totalPages());
        assertTrue(result.pagination().hasPrevious());
        assertFalse(result.pagination().hasNext());
    }

    @Test
    void updateChecksVersionAndRenames() {
        when(repository.findById(new CustomerId(id))).thenReturn(Optional.of(active()));
        var result = service.update(new UpdateCustomerCommand(id, "  New Name  ", 0));
        assertEquals("New Name", result.fullName());
        assertEquals(NOW, result.updatedAt());
        assertThrows(ConcurrentCustomerModificationException.class,
                () -> service.update(new UpdateCustomerCommand(id, "Again", 3)));
    }

    @Test
    void deactivateChecksStateAndVersion() {
        when(repository.findById(new CustomerId(id))).thenReturn(Optional.of(active()));
        assertEquals(CustomerStatus.INACTIVE,
                service.deactivate(new ChangeCustomerStatusCommand(id, 0)).status());
        when(repository.findById(new CustomerId(id))).thenReturn(Optional.of(inactive()));
        assertThrows(CustomerStateException.class,
                () -> service.deactivate(new ChangeCustomerStatusCommand(id, 0)));
    }

    @Test
    void reactivateChecksStateAndMissingCustomer() {
        when(repository.findById(new CustomerId(id))).thenReturn(Optional.of(inactive()));
        assertEquals(CustomerStatus.ACTIVE,
                service.reactivate(new ChangeCustomerStatusCommand(id, 0)).status());
        when(repository.findById(new CustomerId(id))).thenReturn(Optional.empty());
        assertThrows(CustomerNotFoundException.class,
                () -> service.reactivate(new ChangeCustomerStatusCommand(id, 0)));
    }

    private Customer active() {
        return Customer.restore(new CustomerId(id), number, "Synthetic", CustomerStatus.ACTIVE,
                NOW.minusSeconds(60), NOW.minusSeconds(60), 0);
    }

    private Customer inactive() {
        return Customer.restore(new CustomerId(id), number, "Synthetic", CustomerStatus.INACTIVE,
                NOW.minusSeconds(60), NOW.minusSeconds(60), 0);
    }
}
