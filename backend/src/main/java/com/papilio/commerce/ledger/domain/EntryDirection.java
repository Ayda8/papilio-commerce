package com.papilio.commerce.ledger.domain;
public enum EntryDirection {
    DEBIT, CREDIT;
    public EntryDirection opposite() { return this == DEBIT ? CREDIT : DEBIT; }
}
