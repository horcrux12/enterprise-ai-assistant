package com.nexabank.account.application.exception;

public class CustomerServiceUnavailableException extends RuntimeException {
    public CustomerServiceUnavailableException() {
        super("Customer service is temporarily unavailable");
    }
}
