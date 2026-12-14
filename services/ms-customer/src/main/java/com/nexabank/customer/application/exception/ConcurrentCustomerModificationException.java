package com.nexabank.customer.application.exception;

public class ConcurrentCustomerModificationException extends RuntimeException {
    public ConcurrentCustomerModificationException() { super("Customer was modified by another request"); }
}
