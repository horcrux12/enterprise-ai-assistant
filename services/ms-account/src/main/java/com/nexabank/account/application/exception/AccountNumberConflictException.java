package com.nexabank.account.application.exception;

public class AccountNumberConflictException extends RuntimeException {
    public AccountNumberConflictException() {
        super("Account number already exists");
    }
}
