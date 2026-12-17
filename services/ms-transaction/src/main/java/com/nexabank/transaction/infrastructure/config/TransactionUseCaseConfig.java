package com.nexabank.transaction.infrastructure.config;

import com.nexabank.transaction.application.port.in.TransactionUseCases;
import com.nexabank.transaction.application.port.out.AccountAccessPolicy;
import com.nexabank.transaction.application.port.out.AccountLookupPort;
import com.nexabank.transaction.application.port.out.TransactionRepository;
import com.nexabank.transaction.application.service.TransactionService;
import com.nexabank.transaction.infrastructure.transaction.TransactionalTransactionUseCases;
import java.time.Clock;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class TransactionUseCaseConfig {
    @Bean
    Clock transactionClock() {
        return Clock.systemUTC();
    }

    @Bean
    @ConditionalOnMissingBean(AccountAccessPolicy.class)
    AccountAccessPolicy localDevelopmentAccountAccessPolicy() {
        // Phase 03 replaces this permissive hook with authenticated owner/RBAC enforcement.
        return account -> {};
    }

    @Bean
    TransactionUseCases transactionUseCases(TransactionRepository repository, AccountLookupPort accountLookup,
                                            AccountAccessPolicy accessPolicy,
                                            @NonNull PlatformTransactionManager transactionManager) {
        TransactionTemplate write = new TransactionTemplate(transactionManager);
        TransactionTemplate read = new TransactionTemplate(transactionManager);
        read.setReadOnly(true);
        return new TransactionalTransactionUseCases(
                new TransactionService(repository, accountLookup, accessPolicy), write, read);
    }
}
