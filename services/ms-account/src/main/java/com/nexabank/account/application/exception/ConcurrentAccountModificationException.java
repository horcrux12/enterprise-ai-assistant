package com.nexabank.account.application.exception;

public class ConcurrentAccountModificationException extends RuntimeException {
    public ConcurrentAccountModificationException() {
        super("Account was modified by another request");
    }
}
