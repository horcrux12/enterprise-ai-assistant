package com.nexabank.account.application.exception;

public class AccountNumberExhaustedException extends RuntimeException {
    public AccountNumberExhaustedException() {
        super("Account number sequence exhausted");
    }
}
