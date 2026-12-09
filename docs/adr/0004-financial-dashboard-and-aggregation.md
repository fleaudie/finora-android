# ADR-004: Financial Dashboard and Aggregation

## Status

Accepted

## Date

2026-12-09

## Context

Finora requires a reactive financial overview that remains
consistent with its existing transaction and account balance
model.

Financial summaries must support multiple currencies,
archived accounts and monthly reporting without introducing
duplicated persisted financial state.

## Decision

- Derive dashboard summaries from existing account and
  transaction records.
- Reuse shared account balance calculation logic.
- Use the same observed transaction collection for account
  balance and dashboard summary calculations.
- Aggregate balances and financial metrics separately
  for each currency.
- Do not perform implicit currency conversion.
- Include archived accounts in total financial balances.
- Exclude archived accounts from the active account list.
- Exclude transfers from monthly income, expenses and
  net cash flow.
- Use transaction occurrence dates for monthly reporting.
- Represent monthly periods using YearMonth and ZoneId.
- Observe month transitions and timezone changes.
- Use BigInteger for intermediate arithmetic.
- Represent unrepresentable monetary results as unavailable.
- Expose explicit loading, empty, content and error states.
- Provide manual retry after observation failures.
- Do not persist dashboard summaries independently.

## Rationale

Derived summaries prevent duplicated financial state and
reduce the risk of inconsistent persisted aggregates.

Currency-separated reporting avoids misleading financial
totals without requiring exchange-rate services.

Archived accounts remain part of historical financial
records and retain their calculated balances.

Timezone-aware period boundaries ensure that monthly
reporting follows the user's local calendar.

Explicit error states and retry improve observation
recovery without introducing unnecessary infrastructure.

## Consequences

### Positive

- Reactive financial summaries.
- Reliable currency-separated reporting.
- Shared financial calculation logic.
- No database schema changes.
- No additional paid services or dependencies.
- Testable financial and temporal behavior.
- Offline-first operation.

### Trade-offs

- Financial summaries require recalculation when observed
  data changes.
- Independent repository flows may temporarily expose
  inconsistent database snapshots.
- Large transaction histories may require optimization.
- Unrepresentable monetary results remain possible until
  write-time overflow prevention is implemented.
- Currency conversion and consolidated base-currency
  reporting are not supported.
- Archived account inclusion differs from active account
  totals on the Accounts screen.

## Validation

- 38 successful automated tests.
- 46 successful manual end-to-end checks.
- Debug build, unit tests, Android Lint, ktlint and
  Detekt checks passed.

## Review Conditions

Reevaluate this decision when introducing:

- Financial analytics and reporting.
- Budget planning and tracking.
- Exchange-rate conversion.
- Atomic financial observation.
- Large transaction history optimization.
- Production financial correctness hardening.

## Related Documents

- [ADR-003: Transaction and Account Balance Model](0003-transaction-and-balance-model.md)
- [Architecture](../architecture.md)
- [Technical Debt Register](../technical-debt.md)
