package com.papilio.commerce.shared.money;

/** Supported accounting units; USDT is an application-defined token code. */
public enum CurrencyCode {
    IRR(0), USD(2), EUR(2), USDT(6);

    private final int scale;

    CurrencyCode(int scale) {
        this.scale = scale;
    }

    public int scale() {
        return scale;
    }
}
