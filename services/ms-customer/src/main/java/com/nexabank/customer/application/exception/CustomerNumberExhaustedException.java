package com.nexabank.customer.application.exception;

public class CustomerNumberExhaustedException extends RuntimeException {
    public CustomerNumberExhaustedException() { super("Customer number capacity has been reached"); }
}
