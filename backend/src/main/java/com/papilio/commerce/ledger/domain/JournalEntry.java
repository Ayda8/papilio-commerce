package com.papilio.commerce.ledger.domain;
import com.papilio.commerce.shared.money.CurrencyCode;
import com.papilio.commerce.shared.money.CurrencyMismatchException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Validated immutable journal candidate. Persistence and posting are separate concerns. */
public final class JournalEntry {
    private final UUID id;
    private final String reference;
    private final Instant occurredAt;
    private final List<JournalLine> lines;
    private final CurrencyCode currency;
    private final UUID reversalOf;

    private JournalEntry(UUID id, String reference, Instant occurredAt,
                         List<JournalLine> lines, UUID reversalOf) {
        this.id = Objects.requireNonNull(id, "id");
        this.reference = Objects.requireNonNull(reference, "reference");
        this.occurredAt = Objects.requireNonNull(occurredAt, "occurredAt");
        if (reference.isBlank() || reference.length() > 128 || !reference.equals(reference.strip())
                || reference.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Invalid journal reference");
        }
        Objects.requireNonNull(lines, "lines");
        if (lines.size() < 2 || lines.size() > 1000) {
            throw new IllegalArgumentException("Journal requires 2 to 1000 lines");
        }
        this.lines = List.copyOf(lines);
        if (this.lines.size() < 2 || this.lines.size() > 1000) {
            throw new IllegalArgumentException("Invalid journal snapshot size");
        }
        this.currency = this.lines.getFirst().amount().currency();
        this.reversalOf = reversalOf;
        BigDecimal debit = BigDecimal.ZERO;
        BigDecimal credit = BigDecimal.ZERO;
        Map<UUID, Account> accounts = new HashMap<>();
        Map<UUID, BigDecimal> netByAccount = new HashMap<>();
        for (JournalLine line : this.lines) {
            if (line.amount().currency() != currency) {
                throw new CurrencyMismatchException(currency, line.amount().currency());
            }
            Account previous = accounts.putIfAbsent(line.account().id(), line.account());
            if (previous != null && !previous.equals(line.account())) {
                throw new IllegalArgumentException("Conflicting account definitions");
            }
            BigDecimal amount = line.amount().amount();
            boolean isDebit = line.direction() == EntryDirection.DEBIT;
            if (isDebit) debit = debit.add(amount);
            else credit = credit.add(amount);
            netByAccount.merge(line.account().id(), isDebit ? amount : amount.negate(), BigDecimal::add);
        }
        if (accounts.size() < 2 || debit.signum() == 0 || debit.compareTo(credit) != 0) {
            throw new IllegalArgumentException("Journal must balance across at least two accounts");
        }
        if (netByAccount.values().stream().allMatch(value -> value.signum() == 0)) {
            throw new IllegalArgumentException("Journal must have a nonzero net effect on accounts");
        }
    }

    public static JournalEntry create(UUID id, String reference, Instant occurredAt, List<JournalLine> lines) {
        return new JournalEntry(id, reference, occurredAt, lines, null);
    }

    public JournalEntry reverse(UUID newId, String newReference, Instant reversalTime) {
        Objects.requireNonNull(newId, "newId");
        Objects.requireNonNull(reversalTime, "reversalTime");
        if (id.equals(newId) || reference.equals(newReference) || reversalTime.isBefore(occurredAt)) {
            throw new IllegalArgumentException("Reversal requires new identity, reference and valid time");
        }
        if (reversalOf != null) throw new IllegalStateException("Reversal of reversal is not supported");
        return new JournalEntry(newId, newReference, reversalTime,
                lines.stream().map(JournalLine::reversed).toList(), id);
    }

    public UUID id() { return id; }
    public String reference() { return reference; }
    public Instant occurredAt() { return occurredAt; }
    public List<JournalLine> lines() { return lines; }
    public CurrencyCode currency() { return currency; }
    public Optional<UUID> reversalOf() { return Optional.ofNullable(reversalOf); }
}
