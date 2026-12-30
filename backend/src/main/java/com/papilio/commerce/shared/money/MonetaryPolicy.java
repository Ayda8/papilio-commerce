package com.papilio.commerce.shared.money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Exact canonical representation compatible with a future NUMERIC(25,6) column. */
public final class MonetaryPolicy {
    public static final int MAX_INTEGER_DIGITS = 19;
    private static final BigDecimal LIMIT = BigDecimal.TEN.pow(MAX_INTEGER_DIGITS);

    private MonetaryPolicy() {}

    // Bound intermediate decimal work before scale-changing arithmetic.
    static BigDecimal checkedOperand(BigDecimal value) {
        Objects.requireNonNull(value, "decimal operand");
        if (value.precision() > 128 || value.scale() < -128 || value.scale() > 128) {
            throw new ArithmeticException("Decimal operand exceeds supported precision or scale");
        }
        return value;
    }

    static BigDecimal parse(String value) {
        Objects.requireNonNull(value, "amount");
        if (value.length() > 256) {
            throw new IllegalArgumentException("Decimal input too long");
        }
        return checkedOperand(new BigDecimal(value));
    }

    public static BigDecimal normalize(BigDecimal amount, CurrencyCode currency) {
        return normalize(amount, currency, RoundingMode.UNNECESSARY);
    }

    public static BigDecimal normalize(BigDecimal amount, CurrencyCode currency, RoundingMode rounding) {
        checkedOperand(amount);
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(rounding, "rounding");
        BigDecimal normalized = amount.setScale(currency.scale(), rounding);
        if (normalized.abs().compareTo(LIMIT) >= 0) {
            throw new ArithmeticException("Rounded amount exceeds monetary range");
        }
        return normalized;
    }
}
