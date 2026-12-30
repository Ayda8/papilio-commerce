package com.papilio.commerce.ledger.domain;
import com.papilio.commerce.shared.money.Money;
import com.papilio.commerce.shared.money.CurrencyMismatchException;
import java.util.Objects;

public record JournalLine(Account account, EntryDirection direction, Money amount) {
    public JournalLine {
        Objects.requireNonNull(account, "account");
        Objects.requireNonNull(direction, "direction");
        Objects.requireNonNull(amount, "amount");
        if (account.currency() != amount.currency()) {
            throw new CurrencyMismatchException(account.currency(), amount.currency());
        }
        if (!amount.isPositive()) throw new IllegalArgumentException("Journal amount must be positive");
    }
    public JournalLine reversed() { return new JournalLine(account, direction.opposite(), amount); }
}
