package com.nexabank.customer.domain.exception;

public class CustomerValidationException extends RuntimeException {
    public CustomerValidationException(String message) { super(message); }
}
