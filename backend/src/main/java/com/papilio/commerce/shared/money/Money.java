package com.papilio.commerce.shared.money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Immutable signed monetary value. No implicit rounding or currency conversion. */
public record Money(BigDecimal amount, CurrencyCode currency) {
    public Money {
        amount = MonetaryPolicy.normalize(amount, currency);
    }

    public static Money of(String amount, CurrencyCode currency) {
        return new Money(MonetaryPolicy.parse(amount), currency);
    }

    public static Money zero(CurrencyCode currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    public static Money fromToman(BigDecimal toman) {
        return new Money(MonetaryPolicy.checkedOperand(toman).movePointRight(1), CurrencyCode.IRR);
    }

    public Money add(Money other) {
        requireSameCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }

    public Money subtract(Money other) {
        requireSameCurrency(other);
        return new Money(amount.subtract(other.amount), currency);
    }

    public Money negate() {
        return new Money(amount.negate(), currency);
    }

    public Money multiply(BigDecimal factor) {
        return new Money(amount.multiply(MonetaryPolicy.checkedOperand(factor)), currency);
    }

    public Money multiply(BigDecimal factor, RoundingMode rounding) {
        return new Money(MonetaryPolicy.normalize(
                amount.multiply(MonetaryPolicy.checkedOperand(factor)), currency, rounding), currency);
    }

    public Money divide(BigDecimal divisor, RoundingMode rounding) {
        return new Money(amount.divide(MonetaryPolicy.checkedOperand(divisor),
                currency.scale(), Objects.requireNonNull(rounding, "rounding")), currency);
    }

    public boolean isZero() { return amount.signum() == 0; }
    public boolean isPositive() { return amount.signum() > 0; }
    public boolean isNegative() { return amount.signum() < 0; }

    /** Comparison is defined only within the same currency. */
    public int compareTo(Money other) {
        requireSameCurrency(other);
        return amount.compareTo(other.amount);
    }

    private void requireSameCurrency(Money other) {
        Objects.requireNonNull(other, "other");
        if (currency != other.currency) {
            throw new CurrencyMismatchException(currency, other.currency);
        }
    }
}
