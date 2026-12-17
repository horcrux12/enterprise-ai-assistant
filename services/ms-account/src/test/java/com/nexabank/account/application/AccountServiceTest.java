package com.nexabank.account.application;

import com.nexabank.account.application.dto.command.CloseAccountCommand;
import com.nexabank.account.application.dto.command.OpenAccountCommand;
import com.nexabank.account.application.dto.query.AccountSort;
import com.nexabank.account.application.dto.query.ListAccountsQuery;
import com.nexabank.account.application.dto.result.PageResult;
import com.nexabank.account.application.exception.AccountNotFoundException;
import com.nexabank.account.application.exception.ConcurrentAccountModificationException;
import com.nexabank.account.application.exception.CustomerNotFoundException;
import com.nexabank.account.application.exception.CustomerServiceUnavailableException;
import com.nexabank.account.application.port.out.AccountNumberGenerator;
import com.nexabank.account.application.port.out.AccountRepository;
import com.nexabank.account.application.port.out.CustomerLookupPort;
import com.nexabank.account.application.service.AccountService;
import com.nexabank.account.domain.exception.AccountStateException;
import com.nexabank.account.domain.exception.AccountValidationException;
import com.nexabank.account.domain.model.Account;
import com.nexabank.account.domain.model.AccountId;
import com.nexabank.account.domain.model.AccountNumber;
import com.nexabank.account.domain.model.AccountStatus;
import com.nexabank.account.domain.model.CurrencyCode;
import com.nexabank.account.domain.model.CustomerRef;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {
    private static final Instant FIXED_NOW = Instant.parse("2026-02-01T10:15:30Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);

    @Mock AccountRepository repository;
    @Mock AccountNumberGenerator generator;
    @Mock CustomerLookupPort customerLookup;

    @Test
    void opensAccountWhenCustomerExists() {
        UUID customerId = UUID.randomUUID();
        when(customerLookup.exists(customerId)).thenReturn(true);
        when(generator.next()).thenReturn(new AccountNumber("ACCT-0000000007"));
        when(repository.create(any())).thenAnswer(inv -> inv.getArgument(0));

        var service = new AccountService(repository, generator, customerLookup, FIXED_CLOCK);
        var result = service.open(new OpenAccountCommand(customerId, "usd"));

        assertEquals("ACCT-0000000007", result.accountNumber());
        assertEquals(customerId, result.customerId());
        assertEquals("USD", result.currency());
        assertEquals(AccountStatus.OPEN, result.status());
        assertEquals(FIXED_NOW, result.openedAt());
        assertEquals(0L, result.version());
    }

    @Test
    void rejectsMissingCustomerAndPropagatesUpstreamOutage() {
        UUID customerId = UUID.randomUUID();
        var service = new AccountService(repository, generator, customerLookup, FIXED_CLOCK);

        when(customerLookup.exists(customerId)).thenReturn(false);
        assertThrows(CustomerNotFoundException.class, () -> service.open(new OpenAccountCommand(customerId, "USD")));

        when(customerLookup.exists(customerId)).thenThrow(new CustomerServiceUnavailableException());
        assertThrows(CustomerServiceUnavailableException.class,
                () -> service.open(new OpenAccountCommand(customerId, "USD")));

        assertThrows(AccountValidationException.class, () -> service.open(new OpenAccountCommand(customerId, "BAD1")));
        verifyNoInteractions(generator, repository);
    }

    @Test
    void getsListsAndClosesWithVersionCheck() {
        UUID accountId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        Account existing = Account.restore(new AccountId(accountId), new AccountNumber("ACCT-0000000009"),
                new CustomerRef(customerId), new CurrencyCode("IDR"), AccountStatus.OPEN,
                FIXED_NOW.minusSeconds(60), FIXED_NOW.minusSeconds(60), 2L);
        var service = new AccountService(repository, generator, customerLookup, FIXED_CLOCK);

        when(repository.findById(new AccountId(accountId))).thenReturn(Optional.of(existing));
        when(repository.update(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repository.list(any())).thenReturn(new PageResult<>(List.of(existing), 1, 0, 20));

        assertEquals("ACCT-0000000009", service.getById(accountId).accountNumber());
        assertEquals(1, service.list(new ListAccountsQuery(0, 20, AccountSort.OPENED_AT, true, customerId, null))
                .pagination().totalElements());

        assertThrows(ConcurrentAccountModificationException.class,
                () -> service.close(new CloseAccountCommand(accountId, 1L)));

        var closed = service.close(new CloseAccountCommand(accountId, 2L));
        assertEquals(AccountStatus.CLOSED, closed.status());
        assertEquals(FIXED_NOW, closed.updatedAt());

        assertThrows(AccountStateException.class, () -> service.close(new CloseAccountCommand(accountId, 2L)));
        assertThrows(AccountNotFoundException.class, () -> service.getById(UUID.randomUUID()));
    }
}
