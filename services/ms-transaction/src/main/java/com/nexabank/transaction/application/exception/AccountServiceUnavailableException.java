package com.nexabank.transaction.application.exception;

public class AccountServiceUnavailableException extends RuntimeException {
    public AccountServiceUnavailableException() {
        super("Account service is temporarily unavailable");
    }
}
