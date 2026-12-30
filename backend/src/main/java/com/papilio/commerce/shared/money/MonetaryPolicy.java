package com.papilio.commerce.shared.money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Exact canonical representation compatible with a future NUMERIC(25,6) column. */
public final class MonetaryPolicy {
    public static final int MAX_INTEGER_DIGITS = 19;
    private static final BigDecimal LIMIT = BigDecimal.TEN.pow(MAX_INTEGER_DIGITS);

    private MonetaryPolicy() {}

    public static BigDecimal normalize(BigDecimal amount, CurrencyCode currency) {
        return normalize(amount, currency, RoundingMode.UNNECESSARY);
    }

    public static BigDecimal normalize(BigDecimal amount, CurrencyCode currency, RoundingMode rounding) {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(rounding, "rounding");
        if (amount.abs().compareTo(LIMIT) >= 0) {
            throw new ArithmeticException("Amount exceeds monetary range");
        }
        BigDecimal normalized = amount.setScale(currency.scale(), rounding);
        if (normalized.abs().compareTo(LIMIT) >= 0) {
            throw new ArithmeticException("Rounded amount exceeds monetary range");
        }
        return normalized;
    }
}
