package com.example.lr3.exception;

public class CalculationNotFoundException extends RuntimeException {
    public CalculationNotFoundException(String message) {
        super(message);
    }
}
