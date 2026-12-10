# ADR-006: Financial Analytics and Report Export

## Status

Accepted

## Date

2026-12-10

## Context

Finora requires financial analytics and reporting to help
users understand income, expenses, savings, category
distribution and financial changes over time.

The feature must remain consistent with existing financial
calculations, transaction persistence, currency-aware
monetary models and offline-first architecture.

Report generation must not require external services,
broad storage permissions or additional paid dependencies.

## Decision

- Derive financial analytics from existing transaction
  and category records.
- Do not persist derived analytical results independently.
- Share cash flow calculation logic between the dashboard
  and financial analytics.
- Exclude transfer transactions from income and expense
  analytics.
- Calculate financial analytics independently for each
  currency.
- Use BigInteger for intermediate monetary aggregation.
- Use BigDecimal for percentage calculations.
- Represent unrepresentable monetary results as unavailable.
- Represent reporting periods using LocalDate and ZoneId.
- Use inclusive start and exclusive end timestamp boundaries.
- Support preset and custom reporting periods.
- Compare complete calendar months with the previous
  calendar month.
- Compare custom periods with an immediately preceding
  period of equal duration.
- Display six complete calendar months of financial trends.
- Preserve historical reporting for archived categories.
- Use reactive repository observation through Kotlin Flow.
- Perform financial aggregation outside the main UI thread.
- Implement interactive charts using Jetpack Compose Canvas.
- Use a separate ViewModel for report export.
- Capture a report snapshot before destination selection.
- Generate CSV content in the platform-independent domain
  layer.
- Perform Android document writing in the application layer.
- Use Android Storage Access Framework for destination
  selection.
- Export only the selected reporting currency.
- Use UTF-8 CSV encoding with a byte order mark.
- Apply CSV escaping and spreadsheet formula injection
  mitigation to user-controlled text.
- Preserve Room schema version 4.

## Rationale

Derived financial analytics prevents duplicated financial
state and ensures that transaction changes are reflected
in reports.

Shared cash flow calculations improve consistency between
dashboard summaries and analytical results.

Currency-specific aggregation avoids misleading financial
totals across incompatible currencies.

Timezone-aware reporting periods provide reliable calendar
date filtering.

Compose Canvas provides sufficient charting functionality
without introducing additional dependencies.

CSV provides an interoperable report format that can be
opened using common spreadsheet and data analysis tools.

Storage Access Framework provides user-controlled document
destinations without broad filesystem access.

Separating report generation from Android file writing
keeps financial reporting independently testable.

Capturing the report snapshot before destination selection
preserves the financial context selected by the user.

## Consequences

### Positive

- Reactive and currency-aware financial analytics.
- Consistent dashboard and analytics calculations.
- Flexible reporting period selection.
- Interactive financial visualization.
- Offline financial report generation.
- User-controlled report destinations.
- Independently testable CSV generation.
- No additional database migrations.
- No broad storage permissions.
- No additional charting or paid service dependencies.

### Trade-offs

- Complete transaction collection observation may increase
  calculation and memory costs for large histories.
- Transaction and category flows may represent different
  database snapshots.
- Monthly trends can include transactions outside a
  selected custom date range.
- Independently rounded category percentages may not sum
  to exactly 100%.
- Pending report snapshots are retained in memory.
- Process death restoration requires further work.
- Interrupted exports may leave incomplete documents.
- External document providers may behave differently.
- CSV spreadsheet interpretation may depend on locale and
  application-specific behavior.
- Canvas-based charts require ongoing accessibility and
  layout validation.

## Validation

Financial analytics development introduces:

- 117 additional unit test cases.
- 6 additional instrumentation test cases.
- 12 successful analytics UI smoke checks.
- 19 successful custom date range smoke checks.
- 22 successful CSV export smoke checks.
- 56 successful final end-to-end checks.

Manual validation covers financial accuracy, currency
isolation, reactive updates, date filtering, category
reporting, interactive charts, CSV compatibility,
navigation, theme compatibility and offline behavior.

## Review Conditions

Reevaluate this decision when introducing:

- Large transaction history optimization.
- Database-level financial aggregation.
- Atomic financial observation.
- Financial forecasting.
- Currency conversion.
- Additional report formats.
- Background or scheduled report generation.
- Process death restoration.
- Production export reliability hardening.

## Related Documents

- [ADR-003: Transaction and Account Balance Model](0003-transaction-and-balance-model.md)
- [ADR-004: Financial Dashboard and Aggregation](0004-financial-dashboard-and-aggregation.md)
- [ADR-005: Budget Management and Progress Calculation](0005-budget-management-and-progress-calculation.md)
- [Architecture](../architecture.md)
- [Technical Debt Register](../technical-debt.md)
