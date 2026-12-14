package com.nexabank.customer.application.exception;

public class CustomerNotFoundException extends RuntimeException {
    public CustomerNotFoundException() { super("Customer was not found"); }
}
