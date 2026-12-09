# ADR-005: Budget Management and Progress Calculation

## Status

Accepted

## Date

2026-12-09

## Context

Finora requires monthly budget planning and spending
tracking without introducing duplicated financial state
or mandatory external services.

Budget calculations must remain consistent with the
existing transaction model, currency-aware financial
calculations and offline-first architecture.

## Decision

- Support category-based monthly budgets.
- Represent budget periods using YearMonth.
- Represent monetary values using Money and integer
  minor units.
- Allow one budget per category, month and currency.
- Enforce budget uniqueness at the database level.
- Restrict budget creation and editing to active expense
  categories.
- Require strictly positive budget amounts.
- Derive budget spending from existing expense
  transactions.
- Match transactions by category, currency and monthly
  period.
- Exclude income and transfer transactions.
- Use timezone-aware monthly period boundaries.
- Use BigInteger for intermediate financial arithmetic.
- Use exact integer comparisons for budget status
  classification.
- Use floating-point percentages for presentation only.
- Define warning status at 80% budget usage.
- Distinguish exactly reached and exceeded budget limits.
- Do not persist derived budget progress independently.
- Allow existing archived-category budgets to remain
  visible and deletable.
- Preserve transaction records when deleting budgets.
- Validate and persist budgets within database
  transactions.
- Introduce Room schema version 4 through a
  non-destructive migration.
- Use a dedicated state reducer for synchronous budget
  form and dialog transitions.
- Isolate dashboard budget observation from the main
  financial dashboard.
- Provide explicit error states and retry support.

## Rationale

Derived budget progress prevents duplicated financial
state and ensures that transaction changes are reflected
in budget calculations.

Currency-specific budgets avoid misleading aggregation
across incompatible monetary values.

Database-level uniqueness provides reliable duplicate
prevention independently of presentation validation.

Exact integer comparisons prevent floating-point rounding
from affecting budget status classification.

Independent dashboard budget observation limits the
impact of budget-specific observation failures.

## Consequences

### Positive

- Reactive budget progress.
- Reliable currency-aware spending calculations.
- Database-enforced budget uniqueness.
- Non-destructive database migration.
- Offline-first budget management.
- Testable domain and presentation logic.
- No additional paid services or dependencies.
- Preservation of existing financial records.

### Trade-offs

- Budget and transaction observations are not guaranteed
  to represent the same atomic database snapshot.
- Budget progress requires recalculation when relevant
  observed data changes.
- Large transaction histories may increase calculation
  and memory costs.
- Unrepresentable monetary results may produce budget
  observation errors.
- Archived-category budgets cannot be edited until the
  category is restored.
- The dashboard budget summary and budget management
  screen maintain independent monthly selection.
- Recurring budgets, notifications, forecasting and
  currency conversion are not supported.

## Validation

- 108 successful unit tests.
- 22 instrumentation tests covering Room repository
  behavior and database migration.
- 8 successful integration smoke checks.
- 52 successful manual end-to-end checks.

## Review Conditions

Reevaluate this decision when introducing:

- Financial analytics and reporting.
- Recurring budgets.
- Budget notifications.
- Currency conversion.
- Atomic financial observation.
- Large transaction history optimization.
- Production financial correctness hardening.

## Related Documents

- [ADR-003: Transaction and Account Balance Model](0003-transaction-and-balance-model.md)
- [ADR-004: Financial Dashboard and Aggregation](0004-financial-dashboard-and-aggregation.md)
- [Architecture](../architecture.md)
- [Technical Debt Register](../technical-debt.md)
