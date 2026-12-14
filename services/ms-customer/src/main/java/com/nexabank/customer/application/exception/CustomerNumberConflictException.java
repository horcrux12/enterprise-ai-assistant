package com.nexabank.customer.application.exception;

public class CustomerNumberConflictException extends RuntimeException {
    public CustomerNumberConflictException() { super("Customer number already exists"); }
}
