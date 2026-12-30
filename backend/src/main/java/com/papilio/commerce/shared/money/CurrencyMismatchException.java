package com.papilio.commerce.shared.money;

public final class CurrencyMismatchException extends IllegalArgumentException {
    public CurrencyMismatchException(CurrencyCode expected, CurrencyCode actual) {
        super("Currency mismatch: " + expected + " versus " + actual);
    }
}
