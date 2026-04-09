package com.banking.exceptions;

public class ElementNotFoundException extends RuntimeException {
    
    public ElementNotFoundException(String message) {
        super(message);
    }
}