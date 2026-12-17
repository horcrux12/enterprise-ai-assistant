package com.nexabank.account.infrastructure.config;

import com.nexabank.account.application.port.in.AccountUseCases;
import com.nexabank.account.application.port.out.AccountNumberGenerator;
import com.nexabank.account.application.port.out.AccountRepository;
import com.nexabank.account.application.port.out.CustomerLookupPort;
import com.nexabank.account.application.service.AccountService;
import com.nexabank.account.infrastructure.transaction.TransactionalAccountUseCases;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class AccountUseCaseConfig {
    @Bean
    Clock accountClock() {
        return Clock.systemUTC();
    }

    @Bean
    AccountUseCases accountUseCases(AccountRepository repository, AccountNumberGenerator generator,
                                    CustomerLookupPort customerLookup, Clock clock,
                                    @NonNull PlatformTransactionManager transactionManager) {
        TransactionTemplate write = new TransactionTemplate(transactionManager);
        TransactionTemplate read = new TransactionTemplate(transactionManager);
        read.setReadOnly(true);
        return new TransactionalAccountUseCases(
                new AccountService(repository, generator, customerLookup, clock), write, read);
    }
}
