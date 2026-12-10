# Finora Architecture

## Overview

Finora is designed as a modular, offline-first native Android application.

The architecture follows Clean Architecture principles, MVVM, and Unidirectional Data Flow (UDF).

## Architecture Goals

- Separation of concerns.
- Independent and testable business logic.
- Explicit module boundaries.
- Maintainable and scalable implementation.
- Reliable financial calculations.
- Privacy-first data management.
- No mandatory paid infrastructure.

## Module Structure

| Module | Type | Responsibility |
|---|---|---|
| :app | Android Application | Application entry point, presentation, navigation and dependency injection |
| :core:common | Kotlin JVM | Shared utilities and common abstractions |
| :core:model | Kotlin JVM | Shared models and value objects |
| :domain | Kotlin JVM | Business rules, use cases and repository contracts |
| :data | Android Library | Data sources and repository implementations |

## Module Dependencies

```mermaid
graph TD
    APP[":app"] --> DOMAIN[":domain"]
    APP --> DATA[":data"]
    DOMAIN --> COMMON[":core:common"]
    DOMAIN --> MODEL[":core:model"]
    DATA --> DOMAIN
    DATA --> COMMON
    DATA --> MODEL
```

## Dependency Rules

- The domain layer must remain independent of Android framework APIs.
- Core JVM modules must remain platform-independent.
- Business logic must not depend on presentation components.
- Repository contracts belong to the domain layer.
- Repository implementations belong to the data layer.
- The domain layer must not depend on the data layer.
- Circular module dependencies are prohibited.
- New dependencies must have a clear architectural justification.

## Presentation Layer

The presentation layer uses Jetpack Compose, Material 3,
ViewModels and Unidirectional Data Flow.

Implemented presentation features include:

- Application navigation and shared design system.
- Account management.
- Category management.
- Transaction management.
- Financial dashboard.
- Monthly budget management.
- Budget form validation and state reduction.
- Dashboard budget summary integration.
- Financial analytics and interactive reporting.
- Preset and custom analytics period selection.
- Currency-specific financial visualization.
- CSV report export and export state management.

ViewModels expose immutable UI state through StateFlow.
User interactions are represented as events and processed
by ViewModels or dedicated state reducers.

Composable screens collect state using lifecycle-aware
collection.

```mermaid
flowchart LR
    UI[Compose UI] -->|User Event| VM[ViewModel]
    VM --> UC[Use Case]
    UC --> REPO[Repository Contract]
    REPO -->|Flow or Result| UC
    UC --> VM
    VM -->|StateFlow| UI
```

Presentation components do not access Room directly.

## Domain Layer

The domain layer contains business rules, repository
contracts and application use cases.

Implemented responsibilities include:

- Monetary calculations.
- Account management.
- Category management and initialization.
- Transaction validation and persistence orchestration.
- Transaction deletion.
- Account balance calculation and observation.
- Currency-aware financial summary calculation.
- Shared account balance calculation.
- Reactive financial dashboard observation.
- Monthly financial period observation.
- Budget validation and persistence orchestration.
- Budget deletion.
- Currency-aware monthly budget progress calculation.
- Budget spending and remaining amount calculation.
- Budget status classification.
- Reactive budget progress observation.
- Shared cash flow and savings rate calculation.
- Category-based financial aggregation.
- Monthly financial trend calculation.
- Financial period comparison.
- Currency-specific analytics aggregation.
- Reactive analytics observation.
- Platform-independent CSV report generation.

Financial business rules remain independent of Android
framework components and persistence implementations.

## Data Layer

The data layer implements repository contracts using
Room for structured local financial data.

### Database

The current Room database schema version is 4.

| Table | Responsibility |
|---|---|
| accounts | Account metadata and opening balances |
| categories | Income and expense categories |
| transactions | Income, expense and transfer records |
| budgets | Category-based monthly spending limits |

### Schema Evolution

| Version | Description |
|---|---|
| 1 | Initial account persistence |
| 2 | Category persistence |
| 3 | Transaction persistence and relationships |

Supported migration paths include:

- Version 1 to version 2.
- Version 2 to version 3.
- Version 1 to version 4 through chained migrations.

Migration tests verify schema compatibility and existing
data preservation.

### Data Integrity

- Transactions reference existing accounts and categories.
- Foreign keys protect historical financial relationships.
- Archived accounts and categories remain available to
  historical transactions.
- Repository-level relational validation and writes execute
  within Room transactions.
- Account currency changes are rejected while related
  transactions exist.
- Transfer records reference both source and destination
  accounts.

DataStore remains planned for application preferences.

## Shared Models

The core model module contains platform-independent
models and financial value objects.

Implemented models include:

- Money
- Account
- AccountType
- AccountBalance
- Category
- CategoryType
- CategoryIcon
- CategoryColor
- Transaction
- TransactionType

Money stores monetary amounts as integer minor units
using Long and an explicit currency code.

Floating-point arithmetic is not used for financial
balance calculations.

## Transaction Architecture

Finora supports three transaction types:

| Type | Source effect | Destination effect | Category |
|---|---|---|---|
| Income | Increase | None | Required |
| Expense | Decrease | None | Required |
| Transfer | Decrease | Increase | Not applicable |

Transaction amounts must be positive.

Transfers are represented by a single transaction record.
Source and destination accounts must be different and
use the same currency.

Cross-currency transfers and exchange-rate conversion
are not currently supported.

See [ADR-003](adr/0003-transaction-and-balance-model.md).

## Account Balance Calculation

Account balances are derived from opening balances and
related transactions.

```text
Current balance =
    Opening balance
    + Income
    - Expenses
    + Incoming transfers
    - Outgoing transfers
```

Current balances are not persisted as independent values.

BigInteger is used for intermediate calculations to
prevent arithmetic overflow.

Results are converted to Long using exact conversion.

When a balance cannot be represented or validated, it is
reported as unavailable rather than displaying an
incorrect financial value.

Account and transaction changes trigger reactive balance
recalculation through Kotlin Flow.

Aggregate balances are grouped by currency. Different
currencies are never added together without conversion.

A currency total is unavailable when any included
account balance cannot be calculated.

Archived accounts are excluded from active account totals.

Independent repository flows do not currently guarantee
a single atomic database snapshot. This limitation is
tracked in the technical debt register.

## Financial Dashboard

The financial dashboard provides a reactive overview of
the user's financial position using locally persisted data.

### Financial Summary Rules

- Aggregate monetary values separately for each currency.
- Never combine different currencies into a single balance.
- Include archived accounts in total financial balances.
- Display only active accounts in the dashboard account list.
- Calculate monthly income and expenses using transaction
  occurrence dates.
- Exclude transfers from income, expenses and net cash flow.
- Calculate net cash flow as monthly income minus expenses.
- Use inclusive month start and exclusive month end boundaries.
- Use BigInteger for intermediate financial calculations.
- Represent unrepresentable monetary results as unavailable
  rather than zero.
- Display at most five recent transactions with deterministic
  ordering.

### Reactive Data Flow

```mermaid
flowchart TD
    A[Account Repository] --> D[ObserveDashboardUseCase]
    B[Transaction Repository] --> D
    C[ObserveDashboardPeriodUseCase] --> D
    D --> E[CalculateAccountBalancesUseCase]
    E --> F[CalculateDashboardSummaryUseCase]
    D --> F
    F --> G[DashboardData]
    G --> H[DashboardViewModel]
    H --> I[DashboardScreen]
```

Account balance and dashboard summary calculations use
the same observed transaction collection.

Account and transaction repository flows remain independent
and do not guarantee an atomic database snapshot.

### Period Management

Dashboard periods are represented using YearMonth and ZoneId.

Period boundaries respect the device timezone and daylight
saving time rules.

The period observer detects month transitions and periodically
checks for system timezone changes.

Clock and timezone providers can be controlled in tests.

### Presentation State

DashboardViewModel exposes four UI states:

- Loading
- Empty
- Content
- Error

The dashboard supports explicit retry after observation
failures.

Financial calculations execute on a background dispatcher.
The computation dispatcher can be replaced during testing.

The UI uses lifecycle-aware StateFlow collection and a
single scrollable LazyColumn.

Dashboard navigation reuses the existing top-level navigation
behavior.

### Persistence

Dashboard summaries are derived from existing financial data.

No additional database tables, persisted aggregate balances,
schema migrations or external services are required.


## Dependency Injection

Finora uses Hilt with KSP.

The application module acts as the composition root.

Dependency injection includes:

- Application initialization.
- Room database and DAO provision.
- Repository contract bindings.
- Domain use case provision.
- ViewModel dependency injection.

## Testing Strategy

The project uses multiple testing levels:

| Level | Coverage |
|---|---|
| Model tests | Financial model invariants |
| Domain tests | Validation and balance calculations |
| ViewModel tests | State transitions and user actions |
| Form tests | Input validation and model conversion |
| Filter tests | Transaction matching and date ranges |
| DAO tests | Room queries and persistence |
| Repository integration tests | Relational and currency integrity |
| Migration tests | Database schema evolution |
| Manual end-to-end tests | User workflows and UI behavior |

Automated tests use synthetic financial data.

Transaction management validation includes 43 successful
manual end-to-end checks covering financial calculations,
input validation, filtering, navigation, persistence,
offline behavior and theme compatibility.

Financial dashboard validation includes:

| Test coverage | Automated tests |
|---|---:|
| Financial summary calculations | 17 |
| Dashboard period model | 4 |
| Reactive dashboard observation | 6 |
| Dashboard ViewModel | 7 |
| Automatic period observation | 4 |
| Total | 38 |

All 46 manual dashboard end-to-end checks passed.

The dashboard validation covers multi-currency calculations,
reactive updates, archived account handling, transaction
ordering, period boundaries, timezone changes, error recovery,
navigation, persistence and offline behavior.

## Architecture Evolution

Architecture changes must:

- Respect established module boundaries.
- Preserve testability and maintainability.
- Avoid unnecessary abstractions.
- Remain compatible with zero-cost development.
- Be documented through Architecture Decision Records when significant.

## Related Documentation

- [Technology Baseline](technology-baseline.md)
- [Technical Debt](technical-debt.md)
- [Architecture Decision Records](adr/)
- [Contribution Guidelines](../CONTRIBUTING.md)

## Budget Management Architecture

Budget management follows the existing Clean Architecture,
MVVM and Unidirectional Data Flow principles.

### Core Models

| Model | Responsibility |
|---|---|
| Budget | Category-based monthly spending limit |
| BudgetProgress | Derived spending, remaining amount and usage percentage |
| BudgetStatus | Budget usage classification |

Budget amounts are represented using Money and integer
minor units.

Monthly budget periods are represented using YearMonth.

### Domain Use Cases

| Use Case | Responsibility |
|---|---|
| SaveBudgetUseCase | Validate and persist budgets |
| DeleteBudgetUseCase | Delete existing budgets |
| CalculateBudgetProgressUseCase | Calculate budget usage and status |
| ObserveBudgetProgressUseCase | Observe reactive budget progress |

Budget spending is derived exclusively from expense
transactions matching the budget category, currency and
monthly period.

Income and transfer transactions are excluded.

### Budget Status Rules

| Status | Usage |
|---|---|
| NORMAL | Below 80% |
| WARNING | At least 80% and below 100% |
| LIMIT_REACHED | Exactly 100% |
| EXCEEDED | Above 100% |

Financial calculations use BigInteger for intermediate
arithmetic.

Budget status classification uses exact integer comparisons.
Floating-point percentages are used for presentation only.

### Persistence

Budgets are stored in the Room budgets table.

Each budget is uniquely identified by its ID.

A composite unique index prevents duplicate budgets for
the same category, month and currency.

Budget records reference existing categories through a
foreign key with restricted deletion.

Repository validation and persistence are performed within
a database transaction.

Budget progress, spending totals, remaining amounts and
status values are not persisted independently.

Deleting a budget does not delete its associated financial
transactions.

Existing budgets associated with archived categories remain
visible and deletable. Editing requires an active expense
category.

### Reactive Data Flow

```mermaid
flowchart TD
    BDB[Room Budget Table] --> BR[BudgetRepository]
    TDB[Room Transaction Table] --> TR[TransactionRepository]
    BR --> OBS[ObserveBudgetProgressUseCase]
    TR --> OBS
    OBS --> CALC[CalculateBudgetProgressUseCase]
    CALC --> BVM[BudgetViewModel]
    CALC --> DVM[DashboardBudgetViewModel]
    BVM --> BS[BudgetScreen]
    DVM --> DS[DashboardBudgetSection]
    BS -->|User Actions| BVM
    BVM --> RED[BudgetStateReducer]
    RED --> BVM
    BVM --> SAVE[SaveBudgetUseCase]
    BVM --> DEL[DeleteBudgetUseCase]
    SAVE --> BR
    DEL --> BR
```

### Presentation

BudgetViewModel manages monthly selection, reactive content,
form submission, deletion and operation errors.

BudgetStateReducer handles synchronous UI state transitions.

DashboardBudgetViewModel independently observes budget
progress for the selected dashboard period.

Budget observation failures are isolated from the main
financial dashboard.

Both budget presentation components provide explicit
loading and error states with retry support.

### Database Migration

Schema version 4 introduces the budgets table and its
associated indexes.

Migration 3 to 4 preserves existing account, category
and transaction records.

Previous migration paths remain supported.

### Testing Strategy

Budget management is validated through:

- Domain calculation and validation unit tests.
- Reactive observation unit tests.
- Form validation and state reducer unit tests.
- ViewModel unit tests.
- Room repository instrumentation tests.
- Database migration instrumentation tests.
- Integration smoke testing.
- Manual end-to-end testing.

### Limitations

Budget calculations currently combine independent budget
and transaction repository flows.

Large transaction histories may require optimized
database-level aggregation.

Unrepresentable monetary results require additional
financial correctness hardening.

Recurring budgets, budget notifications, forecasting and
currency conversion are outside the current scope.


## Financial Analytics Architecture

Financial analytics derives financial insights from existing
transaction and category records without introducing
independently persisted analytical state.

The feature follows the existing Clean Architecture,
MVVM, Unidirectional Data Flow and offline-first principles.

### Core Models

| Model | Responsibility |
|---|---|
| AnalyticsPeriod | Timezone-aware inclusive date range |
| CashFlowSummary | Income, expenses, net cash flow and savings rate |
| CategoryBreakdownItem | Category amount, percentage and transaction count |
| MonthlyTrendItem | Financial summary for a calendar month |
| FinancialMetricComparison | Current, previous and changed monetary values |
| PeriodComparison | Current and previous period comparison |
| CurrencyAnalytics | Complete analytics for a single currency |
| AnalyticsData | Analytics results for the selected period |

Monetary values continue to use the shared Money model
with integer minor units.

Derived analytics results are not stored independently
in the database.

### Domain Use Cases

| Use Case | Responsibility |
|---|---|
| CalculateCashFlowUseCase | Shared income, expense, net cash flow and savings rate calculation |
| CalculateCategoryBreakdownUseCase | Currency-specific category aggregation |
| CalculateMonthlyTrendsUseCase | Calendar-month financial trend calculation |
| CalculatePeriodComparisonUseCase | Current and previous period comparison |
| CalculateAnalyticsUseCase | Composition of financial analytics results |
| ObserveAnalyticsUseCase | Reactive transaction and category observation |
| GenerateAnalyticsCsvUseCase | Platform-independent CSV report generation |

AnalyticsCsvFormatter isolates monetary formatting,
decimal formatting, CSV escaping and spreadsheet formula
injection mitigation from report composition.

CalculateDashboardSummaryUseCase reuses the shared
cash flow calculation logic to maintain consistent
financial summaries across features.

### Financial Calculation Rules

- Income and expenses are calculated independently.
- Transfer transactions are excluded from financial analytics.
- Financial results are grouped by currency.
- Currency conversion is not performed.
- Net cash flow equals income minus expenses.
- Savings rate equals net cash flow divided by income,
  multiplied by 100.
- Savings rate is unavailable when income is zero.
- BigInteger is used for intermediate monetary aggregation.
- BigDecimal is used for financial percentage calculations.
- Percentages are rounded to two decimal places using
  HALF_UP rounding.
- Monetary results outside the Long representation are
  reported as unavailable.
- Category percentages are rounded independently and may
  not sum to exactly 100%.
- Historical transactions associated with archived
  categories remain included.
- Missing category metadata does not remove historical
  transactions from analytics.

### Period Management

AnalyticsPeriod represents an inclusive start date and
inclusive end date using LocalDate and ZoneId.

Transaction filtering uses an inclusive start timestamp
and exclusive end timestamp.

Period boundaries are calculated using the selected
timezone rather than fixed 24-hour durations.

Supported period selection includes:

- Current calendar month.
- Previous calendar month.
- Last seven days, including today.
- Last thirty days, including today.
- Current year through today.
- Custom inclusive date ranges.
- Previous and next calendar month navigation.

Complete calendar months are compared with the preceding
calendar month.

Custom date ranges are compared with the immediately
preceding date range of equal duration.

Percentage changes are unavailable when the previous
monetary value is zero.

Savings rate changes are expressed in percentage points.

Monthly trends display six complete calendar months
ending with the selected period's final month.

Consequently, monthly trends may include transactions
outside the selected custom date range.

Material 3 date picker timestamps are converted using UTC
to preserve calendar dates independently of the financial
reporting timezone.

### Reactive Data Flow

```mermaid
flowchart TD
    ROOM[Room Database] --> TR[Transaction Repository]
    ROOM --> CR[Category Repository]
    TR --> OBS[ObserveAnalyticsUseCase]
    CR --> OBS
    OBS --> CALC[CalculateAnalyticsUseCase]
    CALC --> VM[AnalyticsViewModel]
    VM --> UI[AnalyticsScreen]
    UI -->|AnalyticsAction| VM
```

ObserveAnalyticsUseCase combines transaction and category
repository flows.

CalculateAnalyticsUseCase composes the financial summary,
category breakdowns, monthly trends and period comparison
for each supported currency.

AnalyticsViewModel performs analytics computation on a
background computation dispatcher.

Changes to the selected reporting period replace the
previous observation using flatMapLatest.

Explicit retry support allows observation to be restarted
after a recoverable upstream failure.

### Presentation

AnalyticsViewModel exposes immutable AnalyticsUiState
through StateFlow.

Supported presentation states include:

- Loading.
- Empty.
- Content.
- Error.

User interactions are represented through AnalyticsAction.

The analytics screen provides currency selection, date
filtering, financial summary cards, category breakdowns,
monthly trend charts and period comparisons.

Charts are implemented using Jetpack Compose Canvas without
additional charting dependencies.

Category selection and monthly trend selection provide
interactive access to financial details.

The selected currency is retained in ViewModel state when
possible.

### CSV Report Export

CSV export is separated from reactive financial analytics
observation.

```mermaid
flowchart TD
    UI[Analytics Export Button] --> VM[AnalyticsExportViewModel]
    VM --> SNAP[Pending Report Snapshot]
    UI --> SAF[Storage Access Framework]
    SAF -->|Destination URI| VM
    SNAP --> CSV[GenerateAnalyticsCsvUseCase]
    CSV --> FMT[AnalyticsCsvFormatter]
    CSV --> WRITER[AnalyticsCsvFileWriter]
    WRITER --> CR[Android ContentResolver]
    CR --> FILE[CSV Document]
    VM --> STATE[AnalyticsExportState]
    STATE --> UI
```

AnalyticsExportViewModel captures the selected reporting
period and currency analytics before launching the
document creation flow.

The report snapshot prevents subsequent analytics changes
from replacing the prepared export content.

GenerateAnalyticsCsvUseCase produces a platform-independent
CSV representation of the selected financial report.

AnalyticsCsvFileWriter performs Android-specific document
writing through ContentResolver on an IO dispatcher.

Android Storage Access Framework allows users to select
the report destination without broad storage permissions.

Export states include:

- Idle.
- Exporting.
- Success.
- Error.

Expected IO, security and invalid argument failures are
represented as export error states.

Production error logging excludes financial report
contents, destination paths and exception messages.

### CSV Format

The report contains a consistent ten-column structure:

| Column | Meaning |
|---|---|
| Section | Financial report section |
| Item | Financial metric or category |
| Period Start | Inclusive start date |
| Period End | Inclusive end date |
| Currency | Currency code |
| Amount | Current monetary amount |
| Previous Amount | Previous period monetary amount |
| Change | Absolute monetary change |
| Percentage | Percentage or percentage-point change |
| Transaction Count | Number of associated transactions |

CSV report sections include:

- Financial summary.
- Income category breakdown.
- Expense category breakdown.
- Monthly trends.
- Period comparison.
- Previous period metadata.

CSV output uses UTF-8 encoding with a byte order mark,
comma delimiters, CRLF record separators and ISO date
formatting.

Monetary values are exported in major currency units using
currency-specific fractional precision.

Unavailable values are represented by empty fields.

CSV fields are quoted and embedded quotation marks are
escaped.

User-controlled category names receive spreadsheet formula
injection mitigation. Negative financial values remain
numeric.

CSV export is an analytical report and is not intended
to replace full database backup and restoration.

### Persistence

Financial analytics uses existing transaction and category
repositories.

No new Room entities, tables or database migrations are
required.

Room schema version 4 remains unchanged.

The feature does not require network access, external
analytics services or additional paid dependencies.

### Testing Strategy

Automated coverage includes:

- Analytics period boundaries and timezone handling.
- Shared financial calculations.
- Monetary overflow handling.
- Currency isolation.
- Category breakdown calculation.
- Monthly trend calculation.
- Previous-period comparison.
- Reactive transaction and category observation.
- Analytics ViewModel state transitions.
- Date preset and date picker conversion.
- CSV report generation and escaping.
- Spreadsheet formula injection mitigation.
- Export filename generation.
- Export ViewModel state transitions.
- Export snapshot handling.
- Expected export failure handling.
- Android file writing and UTF-8 encoding.

Manual validation includes 109 successful checks across
analytics UI, custom date selection, CSV export and final
end-to-end regression testing.

### Limitations

- Analytics aggregation currently processes complete
  observed transaction collections.
- Transaction and category observations do not guarantee
  a single atomic database snapshot.
- Automatic live date rollover requires further evaluation.
- Analytics selection and pending export snapshots are not
  guaranteed to survive process death.
- Failed or interrupted exports may leave partially written
  destination documents.
- External document provider behavior requires additional
  integration coverage.
- CSV import behavior may vary according to spreadsheet
  locale settings.
- Formula injection mitigation does not guarantee identical
  behavior across all spreadsheet applications.
- Financial forecasting, currency conversion and PDF
  reporting are outside the current implementation scope.

See the Technical Debt Register for deferred improvements.
