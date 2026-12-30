# ADR 0002: Double-entry ledger domain

Status: proposed.

Journal entries are immutable validated candidates, not proof of durable posting. Each entry has 2–1000 positive lines, at least two distinct account IDs, one currency, and equal debit and credit totals. Account definitions must agree for repeated IDs. Totals use exact BigDecimal without the individual Money range restriction. Normal account direction is descriptive, not a restriction on postings.

Full reversals swap all directions, preserve amounts and accounts, and reference the original ID. Reversal of a reversal is excluded in this initial policy. Partial refunds and adjustments are separate future business events. Multiple reversal candidates can be constructed in memory: the persistence layer must enforce unique reversal of a posted original atomically. Reference uniqueness, account existence/status, authorization, idempotency, period controls, timestamps, and durable immutability must also be enforced at posting time. No balances, database tables, APIs or real payment handling are implemented here.

Single-currency entries deliberately exclude FX. Account codes and journal reference lengths and the 1000-line cap are proposed internal constraints. Account chart, tenant boundaries, provider settlement rules and accounting policies require business confirmation.

Example: verified wallet top-up debits gateway receivable and credits customer wallet liability, subject to actual provider settlement terms.

For this commerce ledger, reject entries whose net effect is zero on every account; mixed directions on one account remain allowed if the entry has a real net effect. This is a product policy, not a universal accounting requirement. References reject surrounding whitespace and ISO control characters; uniqueness and namespace remain posting-layer responsibilities. A reversal candidate does not prove a refund or settlement occurred.
