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

The presentation layer will use Jetpack Compose, Material 3, ViewModels and Unidirectional Data Flow.

The intended interaction flow is:

```mermaid
flowchart LR
    UI[Compose UI] -->|User Action| VM[ViewModel]
    VM --> UC[Use Case]
    UC --> REPO[Repository Contract]
    REPO -->|Result| UC
    UC --> VM
    VM -->|UI State| UI
```

This represents the intended feature architecture. Feature-specific ViewModels and repositories will be implemented in subsequent development tasks.

## Domain Layer

The domain layer contains application business rules and use cases.

Initial implementation:

- AddMoneyUseCase
- Unit tests for financial addition behavior

Business rules must remain independent of Android framework components and persistence implementations.

## Data Layer

The data layer is responsible for implementing repository contracts and managing data sources.

Planned persistence technologies:

- Room for structured local financial data.
- DataStore for application preferences.

Persistence implementations have not yet been introduced.

## Shared Models

The core model module contains shared models and financial value objects.

The initial Money model provides a foundation for monetary calculations.

Currency validation and currency-specific decimal precision are tracked as technical debt.

## Dependency Injection

Finora uses Hilt with KSP for dependency injection.

The application module acts as the composition root.

Initial implementation:

- FinoraApplication
- UseCaseModule
- AddMoneyUseCase dependency provision

## Testing Strategy

- Unit tests for domain logic and financial models.
- Repository tests when persistence is introduced.
- ViewModel tests when presentation logic is introduced.
- Instrumented and Compose UI tests where appropriate.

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
