# Product requirements (draft)
Independent digital-services commerce platform. Infrastructure management is external.
MVP: ledger, wallet, simulated payments, then orders, catalog and provider integration.
Later: reseller operations, admin UI, Telegram bot, real payment adapters.
Financial invariants: exact monetary arithmetic, explicit currency, balanced postings, immutable posted entries, reversals, idempotency, atomic posting and auditability.
Acceptance: duplicate callbacks cannot duplicate credit; failed provisioning remains recoverable; unauthorized operations are denied.
Open decisions: currency units, provider contract, merchant settlement and refund policy, ownership and licensing.
