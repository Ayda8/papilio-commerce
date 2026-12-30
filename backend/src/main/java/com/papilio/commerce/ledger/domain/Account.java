package com.papilio.commerce.ledger.domain;
import com.papilio.commerce.shared.money.CurrencyCode;
import java.util.Objects;
import java.util.UUID;

/** Immutable account definition; balances are derived from journal lines. */
public record Account(UUID id, String code, AccountType type, CurrencyCode currency) {
    public Account {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(currency, "currency");
        if (!code.matches("[A-Z0-9][A-Z0-9_-]{0,63}")) {
            throw new IllegalArgumentException("Invalid account code");
        }
    }
}
