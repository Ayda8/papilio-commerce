package com.papilio.commerce.ledger.domain;
public enum AccountType {
    ASSET(EntryDirection.DEBIT), LIABILITY(EntryDirection.CREDIT),
    EQUITY(EntryDirection.CREDIT), REVENUE(EntryDirection.CREDIT),
    EXPENSE(EntryDirection.DEBIT);
    private final EntryDirection normalDirection;
    AccountType(EntryDirection normalDirection) { this.normalDirection = normalDirection; }
    public EntryDirection normalDirection() { return normalDirection; }
}
