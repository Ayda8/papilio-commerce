package com.papilio.commerce.shared.money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.*;

class MoneyTest {
    @ParameterizedTest
    @CsvSource({"IRR,0", "USD,2", "EUR,2", "USDT,6"})
    void canonicalScale(CurrencyCode currency, int scale) {
        assertThat(Money.of("1", currency).amount().scale()).isEqualTo(scale);
    }

    @Test
    void exactArithmeticAndImmutability() {
        Money a = Money.of("0.10", CurrencyCode.USD);
        Money b = Money.of("0.20", CurrencyCode.USD);
        assertThat(a.add(b)).isEqualTo(Money.of("0.30", CurrencyCode.USD));
        assertThat(a.subtract(b)).isEqualTo(Money.of("-0.10", CurrencyCode.USD));
        assertThat(a).isEqualTo(Money.of("0.10", CurrencyCode.USD));
        assertThat(a.negate().negate()).isEqualTo(a);
    }

    @Test
    void canonicalEqualityAndHashing() {
        Money a = Money.of("1.0", CurrencyCode.USD);
        Money b = Money.of("1.000", CurrencyCode.USD);
        assertThat(a).isEqualTo(b).hasSameHashCodeAs(b);
        assertThat(a.compareTo(b)).isZero();
        assertThat(a).isNotEqualTo(Money.of("1", CurrencyCode.EUR));
    }

    @Test
    void rejectsMixedCurrency() {
        Money a = Money.zero(CurrencyCode.USD);
        Money b = Money.zero(CurrencyCode.EUR);
        assertThatThrownBy(() -> a.add(b)).isInstanceOf(CurrencyMismatchException.class);
        assertThatThrownBy(() -> a.subtract(b)).isInstanceOf(CurrencyMismatchException.class);
        assertThatThrownBy(() -> a.compareTo(b)).isInstanceOf(CurrencyMismatchException.class);
    }

    @ParameterizedTest
    @CsvSource({"IRR,0.1", "USD,1.001", "EUR,1.001", "USDT,0.0000001"})
    void rejectsFractionalMinorUnits(CurrencyCode currency, String amount) {
        assertThatThrownBy(() -> Money.of(amount, currency)).isInstanceOf(ArithmeticException.class);
    }

    @ParameterizedTest
    @EnumSource(CurrencyCode.class)
    void signedValuesAndZero(CurrencyCode currency) {
        assertThat(Money.zero(currency).isZero()).isTrue();
        assertThat(Money.of("-1", currency).isNegative()).isTrue();
        assertThat(Money.of("1", currency).isPositive()).isTrue();
        assertThat(Money.of("-0", currency)).isEqualTo(Money.zero(currency));
    }

    @Test
    void explicitRounding() {
        Money a = Money.of("0.05", CurrencyCode.USD);
        BigDecimal half = new BigDecimal("0.5");
        assertThatThrownBy(() -> a.multiply(half)).isInstanceOf(ArithmeticException.class);
        assertThat(a.multiply(half, RoundingMode.HALF_EVEN)).isEqualTo(Money.of("0.02", CurrencyCode.USD));
        assertThat(a.multiply(half, RoundingMode.HALF_UP)).isEqualTo(Money.of("0.03", CurrencyCode.USD));
        assertThat(a.multiply(new BigDecimal("2"))).isEqualTo(Money.of("0.10", CurrencyCode.USD));
        assertThat(a.divide(new BigDecimal("2"), RoundingMode.HALF_UP)).isEqualTo(Money.of("0.03", CurrencyCode.USD));
        assertThatThrownBy(() -> a.divide(new BigDecimal("2"), RoundingMode.UNNECESSARY)).isInstanceOf(ArithmeticException.class);
        assertThatThrownBy(() -> a.divide(BigDecimal.ZERO, RoundingMode.HALF_UP)).isInstanceOf(ArithmeticException.class);
    }

    @Test
    void rangeAndOverflow() {
        Money max = Money.of("9999999999999999999.999999", CurrencyCode.USDT);
        assertThatThrownBy(() -> max.add(Money.of("0.000001", CurrencyCode.USDT))).isInstanceOf(ArithmeticException.class);
        assertThatThrownBy(() -> max.negate().subtract(Money.of("0.000001", CurrencyCode.USDT))).isInstanceOf(ArithmeticException.class);
        assertThatThrownBy(() -> Money.of("10000000000000000000", CurrencyCode.IRR)).isInstanceOf(ArithmeticException.class);
        assertThatThrownBy(() -> MonetaryPolicy.normalize(new BigDecimal("9999999999999999999.9"), CurrencyCode.IRR, RoundingMode.UP)).isInstanceOf(ArithmeticException.class);
    }

    @Test
    void tomanIsConvertedExactlyToRial() {
        assertThat(Money.fromToman(new BigDecimal("200000"))).isEqualTo(Money.of("2000000", CurrencyCode.IRR));
        assertThat(Money.fromToman(new BigDecimal("0.1"))).isEqualTo(Money.of("1", CurrencyCode.IRR));
        assertThatThrownBy(() -> Money.fromToman(new BigDecimal("0.01"))).isInstanceOf(ArithmeticException.class);
    }

    @Test
    void rejectsNullAndMalformedInputs() {
        assertThatThrownBy(() -> new Money(null, CurrencyCode.USD)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Money(BigDecimal.ONE, null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> Money.of("not-money", CurrencyCode.USD)).isInstanceOf(NumberFormatException.class);
        assertThatThrownBy(() -> Money.zero(CurrencyCode.USD).add(null)).isInstanceOf(NullPointerException.class);
    }
    @Test
    void rejectsExtremeDecimalOperands() {
        Money a = Money.of("1", CurrencyCode.USD);
        BigDecimal tiny = new BigDecimal("1E-1000000000");
        assertThatThrownBy(() -> Money.of("1E-1000000000", CurrencyCode.USD)).isInstanceOf(ArithmeticException.class);
        assertThatThrownBy(() -> a.multiply(tiny)).isInstanceOf(ArithmeticException.class);
        assertThatThrownBy(() -> a.divide(tiny, RoundingMode.DOWN)).isInstanceOf(ArithmeticException.class);
        assertThatThrownBy(() -> Money.fromToman(tiny)).isInstanceOf(ArithmeticException.class);
        assertThatThrownBy(() -> Money.of("0".repeat(257), CurrencyCode.USD)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void negativeRoundingAndOrdering() {
        Money a = Money.of("-0.05", CurrencyCode.USD);
        assertThat(a.multiply(new BigDecimal("0.5"), RoundingMode.HALF_UP)).isEqualTo(Money.of("-0.03", CurrencyCode.USD));
        assertThat(a.multiply(new BigDecimal("0.5"), RoundingMode.HALF_EVEN)).isEqualTo(Money.of("-0.02", CurrencyCode.USD));
        assertThat(a.compareTo(Money.zero(CurrencyCode.USD))).isNegative();
        assertThat(Money.zero(CurrencyCode.USD).compareTo(a)).isPositive();
    }
}
