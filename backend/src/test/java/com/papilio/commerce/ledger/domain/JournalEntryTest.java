package com.papilio.commerce.ledger.domain;
import com.papilio.commerce.shared.money.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import static org.assertj.core.api.Assertions.*;

class JournalEntryTest {
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");
    private Account account(String code, AccountType type, CurrencyCode currency) {
        return new Account(UUID.randomUUID(), code, type, currency);
    }
    private final Account asset = account("GATEWAY", AccountType.ASSET, CurrencyCode.IRR);
    private final Account liability = account("WALLET", AccountType.LIABILITY, CurrencyCode.IRR);
    private JournalLine line(Account account, EntryDirection direction, String amount) {
        return new JournalLine(account, direction, Money.of(amount, account.currency()));
    }
    private JournalEntry entry(List<JournalLine> lines) {
        return JournalEntry.create(UUID.randomUUID(), "payment-1", NOW, lines);
    }
    private List<JournalLine> balanced() {
        return List.of(line(asset, EntryDirection.DEBIT, "5000000"),
                line(liability, EntryDirection.CREDIT, "5000000"));
    }

    @ParameterizedTest
    @EnumSource(CurrencyCode.class)
    void balancesEachSupportedCurrency(CurrencyCode currency) {
        Account a = account("A", AccountType.ASSET, currency);
        Account b = account("B", AccountType.LIABILITY, currency);
        assertThat(entry(List.of(line(a, EntryDirection.DEBIT, "10"),
                line(b, EntryDirection.CREDIT, "10"))).currency()).isEqualTo(currency);
    }

    @Test void acceptsSplitCredit() {
        Account revenue = account("REVENUE", AccountType.REVENUE, CurrencyCode.IRR);
        assertThat(entry(List.of(line(asset, EntryDirection.DEBIT, "100"),
                line(liability, EntryDirection.CREDIT, "70"),
                line(revenue, EntryDirection.CREDIT, "30"))).lines()).hasSize(3);
    }

    @Test void rejectsUnbalancedAndOneSidedEntries() {
        assertThatThrownBy(() -> entry(List.of(line(asset, EntryDirection.DEBIT, "10"),
                line(liability, EntryDirection.CREDIT, "9")))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> entry(List.of(line(asset, EntryDirection.DEBIT, "10"),
                line(liability, EntryDirection.DEBIT, "10")))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test void rejectsEmptySingleAndSameAccount() {
        assertThatThrownBy(() -> entry(List.of())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> entry(List.of(balanced().getFirst()))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> entry(List.of(line(asset, EntryDirection.DEBIT, "10"),
                line(asset, EntryDirection.CREDIT, "10")))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test void rejectsNonPositiveAndWrongCurrency() {
        assertThatThrownBy(() -> line(asset, EntryDirection.DEBIT, "0")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> line(asset, EntryDirection.DEBIT, "-1")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new JournalLine(asset, EntryDirection.DEBIT, Money.of("1", CurrencyCode.USD)))
                .isInstanceOf(CurrencyMismatchException.class);
    }

    @Test void rejectsMixedCurrencyJournal() {
        Account usd = account("USD", AccountType.LIABILITY, CurrencyCode.USD);
        assertThatThrownBy(() -> entry(List.of(line(asset, EntryDirection.DEBIT, "10"),
                line(usd, EntryDirection.CREDIT, "10")))).isInstanceOf(CurrencyMismatchException.class);
    }

    @Test void defensiveCopy() {
        List<JournalLine> source = new ArrayList<>(balanced());
        JournalEntry e = entry(source);
        source.clear();
        assertThat(e.lines()).hasSize(2);
        assertThatThrownBy(() -> e.lines().clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test void reversalPreservesOriginalAndAmounts() {
        JournalEntry e = entry(balanced());
        JournalEntry r = e.reverse(UUID.randomUUID(), "refund-1", NOW.plusSeconds(1));
        assertThat(r.reversalOf()).contains(e.id());
        assertThat(e.reversalOf()).isEmpty();
        for (int i = 0; i < e.lines().size(); i++) {
            assertThat(r.lines().get(i)).isEqualTo(e.lines().get(i).reversed());
        }
        assertThat(e.lines().getFirst().direction()).isEqualTo(EntryDirection.DEBIT);
        assertThatThrownBy(() -> r.reverse(UUID.randomUUID(), "again", NOW.plusSeconds(2)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test void rejectsInvalidReversalIdentityAndTime() {
        JournalEntry e = entry(balanced());
        assertThatThrownBy(() -> e.reverse(e.id(), "new", NOW)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> e.reverse(UUID.randomUUID(), e.reference(), NOW)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> e.reverse(UUID.randomUUID(), "new", NOW.minusSeconds(1))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test void rejectsConflictingAccountDefinitions() {
        Account conflict = new Account(asset.id(), "OTHER", AccountType.EXPENSE, CurrencyCode.IRR);
        assertThatThrownBy(() -> entry(List.of(line(asset, EntryDirection.DEBIT, "10"),
                line(conflict, EntryDirection.CREDIT, "10")))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test void totalsMayExceedSingleLineLimitWithoutOverflow() {
        String max = "9999999999999999999";
        assertThat(entry(List.of(line(asset, EntryDirection.DEBIT, max),
                line(asset, EntryDirection.DEBIT, max), line(liability, EntryDirection.CREDIT, max),
                line(liability, EntryDirection.CREDIT, max))).lines()).hasSize(4);
    }

    @Test void rejectsInvalidMetadataAndExcessLines() {
        assertThatThrownBy(() -> JournalEntry.create(UUID.randomUUID(), " ", NOW, balanced())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> entry(java.util.Collections.nCopies(1001, balanced().getFirst()))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Account(UUID.randomUUID(), "bad code", AccountType.ASSET, CurrencyCode.IRR)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> entry(null)).isInstanceOf(NullPointerException.class);
    }

    @Test void normalAccountDirections() {
        assertThat(AccountType.ASSET.normalDirection()).isEqualTo(EntryDirection.DEBIT);
        assertThat(AccountType.EXPENSE.normalDirection()).isEqualTo(EntryDirection.DEBIT);
        assertThat(AccountType.LIABILITY.normalDirection()).isEqualTo(EntryDirection.CREDIT);
        assertThat(AccountType.EQUITY.normalDirection()).isEqualTo(EntryDirection.CREDIT);
        assertThat(AccountType.REVENUE.normalDirection()).isEqualTo(EntryDirection.CREDIT);
    }
    @Test void rejectsNetZeroAcrossAllAccounts() {
        assertThatThrownBy(() -> entry(List.of(line(asset, EntryDirection.DEBIT, "10"),
                line(asset, EntryDirection.CREDIT, "10"), line(liability, EntryDirection.DEBIT, "20"),
                line(liability, EntryDirection.CREDIT, "20")))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test void permitsMixedDirectionsOnAccountWithRealNetEffect() {
        assertThat(entry(List.of(line(asset, EntryDirection.DEBIT, "15"),
                line(asset, EntryDirection.CREDIT, "5"), line(liability, EntryDirection.CREDIT, "10"))).lines()).hasSize(3);
    }

    @Test void rejectsAmbiguousReferences() {
        for (String reference : List.of(" payment-1", "payment-1 ", "payment\n1", "x".repeat(129))) {
            assertThatThrownBy(() -> JournalEntry.create(UUID.randomUUID(), reference, NOW, balanced()))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test void reversalCancelsNetEffectPerAccount() {
        JournalEntry e = entry(balanced());
        JournalEntry r = e.reverse(UUID.randomUUID(), "reverse-1", NOW);
        java.util.Map<UUID, java.math.BigDecimal> net = new java.util.HashMap<>();
        java.util.stream.Stream.concat(e.lines().stream(), r.lines().stream()).forEach(l ->
                net.merge(l.account().id(), l.direction() == EntryDirection.DEBIT ? l.amount().amount() : l.amount().amount().negate(), java.math.BigDecimal::add));
        assertThat(net.values()).allMatch(v -> v.signum() == 0);
    }
}
