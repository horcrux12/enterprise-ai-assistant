package com.nexabank.transaction.application.exception;

public class TransactionAccessDeniedException extends RuntimeException {
    public TransactionAccessDeniedException() {
        super("Access to account transactions denied");
    }
}
