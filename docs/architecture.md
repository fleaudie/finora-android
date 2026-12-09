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
