# ADR 0001: Exact monetary values

Status: proposed for review; currency and provider conventions require business confirmation.

Use immutable Java Money record with canonical BigDecimal scale per currency. IRR 0, USD/EUR 2, USDT 6 (application-defined token code, not an ISO fiat code). Toman is an input/display unit: one toman equals ten rial under the assumed current convention. Confirm gateway units and any redenomination before integration.

Reject excess fractional precision unless an explicit rounding mode is supplied. Trailing zeros are accepted. Signed values are valid for arithmetic; payment and wallet modules enforce their own sign constraints. Cross-currency arithmetic and comparison are rejected; FX is out of scope.

Limit absolute amounts to less than 10^19, compatible with proposed NUMERIC(25,6) storage. No persistence or ledger schema in this PR. Future database constraints must enforce per-currency scale and bounds. Never construct monetary amounts from binary floating-point inputs; parse decimal strings at external boundaries. No universal rounding default: each business operation chooses and documents its rule.

USDT precision is an internal policy, not a guarantee of all network or gateway conventions. No live payments or FX rates are implemented.
