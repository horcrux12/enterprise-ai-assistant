package com.nexabank.transaction.application.exception;

public class DuplicateExternalRefConflictException extends RuntimeException {
    public DuplicateExternalRefConflictException() {
        super("External reference already exists with different transaction data");
    }
}
