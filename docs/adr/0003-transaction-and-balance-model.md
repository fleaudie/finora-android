# ADR-003: Transaction and Account Balance Model

## Status

Accepted

## Context

Finora requires reliable financial transaction management
while maintaining an offline-first architecture.

Account balances must remain consistent when transactions
are created, edited or deleted.

Transfers must not introduce duplicate records or
incorrect aggregate balances.

## Decision

- Store monetary values as integer minor units.
- Associate each monetary value with a currency code.
- Require positive transaction amounts.
- Represent income, expense and transfer as explicit
  transaction types.
- Represent a transfer using a single transaction record.
- Require matching currencies for account transfers.
- Derive current account balances from opening balances
  and transaction history.
- Do not persist independently mutable current balances.
- Use BigInteger for intermediate balance calculations.
- Report unrepresentable balances as unavailable.
- Group aggregate balances by currency.
- Preserve historical relationships through archiving
  and foreign key constraints.
- Validate relational integrity within Room transactions.

## Rationale

Derived balances avoid maintaining duplicate financial
state that could become inconsistent after transaction
updates or deletions.

Single-record transfers simplify editing, deletion and
financial history while representing both account effects.

Integer minor units avoid floating-point precision errors.

## Consequences

### Positive

- Predictable financial calculations.
- Reduced risk of duplicated financial state.
- Consistent transfer representation.
- Testable and platform-independent business rules.
- No external financial service dependency.

### Trade-offs

- Balances require recalculation when financial data
  changes.
- Large transaction histories may require optimization.
- Cross-currency transfers are not supported.
- Long limits restrict representable monetary values.
- Independent reactive queries may temporarily expose
  inconsistent snapshots.

## Review Conditions

Reevaluate this decision when introducing:

- Cross-currency transactions.
- Exchange-rate conversion.
- Large transaction history optimization.
- Financial reporting requirements.
- Production financial correctness hardening.

## Related Documents

- [Architecture](../architecture.md)
- [Technical Debt Register](../technical-debt.md)
