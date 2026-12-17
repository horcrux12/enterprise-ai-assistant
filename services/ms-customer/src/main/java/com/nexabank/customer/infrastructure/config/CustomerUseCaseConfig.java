package com.nexabank.customer.infrastructure.config;

import com.nexabank.customer.application.port.in.CustomerUseCases;
import com.nexabank.customer.application.port.out.CustomerNumberGenerator;
import com.nexabank.customer.application.port.out.CustomerRepository;
import com.nexabank.customer.application.service.CustomerService;
import com.nexabank.customer.infrastructure.transaction.TransactionalCustomerUseCases;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class CustomerUseCaseConfig {
    @Bean
    Clock customerClock() { return Clock.systemUTC(); }

    @Bean
    CustomerUseCases customerUseCases(CustomerRepository repository, CustomerNumberGenerator generator,
                                     Clock clock, @NonNull  PlatformTransactionManager transactionManager) {
        TransactionTemplate write = new TransactionTemplate(transactionManager);
        TransactionTemplate read = new TransactionTemplate(transactionManager);
        read.setReadOnly(true);
        return new TransactionalCustomerUseCases(new CustomerService(repository, generator, clock), write, read);
    }
}
