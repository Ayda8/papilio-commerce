# Architecture (proposed)
Java 21, Spring Boot, PostgreSQL, Flyway, Maven. Modular monolith with one deployment initially.
Planned modules: identity, catalog, order, payment, wallet, ledger, reseller, integration, notification.
Use explicit module interfaces for synchronous operations within a shared transaction; use transactional outbox for durable asynchronous effects. Ledger owns financial postings. External provider calls must not be treated as part of a database transaction.
Spring Modulith enforcement and actual domain packages will be added with domain implementation. No real credentials or production payment endpoints in this foundation.
Security defaults deny all requests except health. Authentication and authorization design precede business endpoints.
