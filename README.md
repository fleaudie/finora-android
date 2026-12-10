# Finora

**A modern, offline-first personal finance management application for Android.**

![Status](https://img.shields.io/badge/status-in%20development-orange)
![Platform](https://img.shields.io/badge/platform-Android-green)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-purple)
![Min SDK](https://img.shields.io/badge/minSdk-26-blue)
![Version](https://img.shields.io/badge/version-0.1.0--alpha-blue)

## Overview

Finora is a native Android application designed to help users manage their personal finances, track expenses, organize accounts, and develop better financial habits.

The project emphasizes maintainability, scalability, privacy, and a modern Android development experience through established software engineering practices.

## Product Principles

- Offline-first experience.
- Privacy-first financial data management.
- Modern and accessible user interface.
- Modular and maintainable architecture.
- Reliable financial calculations.
- Zero-cost development infrastructure.

## Features

- [x] Application design system and navigation
- [x] Account management
- [x] Category management
- [x] Income and expense tracking
- [x] Account-to-account transfers
- [x] Transaction creation, editing and deletion
- [x] Transaction history and filtering
- [x] Automatic account balance calculation
- [x] Offline financial data persistence
- [x] Financial dashboard
- [x] Budget planning and tracking
- [x] Financial analytics and reports
- [x] Application settings
- [x] Local backup and restore

## Technology Stack

| Category | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose |
| Design System | Material 3 |
| Architecture | Clean Architecture, MVVM, UDF |
| Dependency Injection | Hilt |
| Symbol Processing | KSP |
| Preferences | Jetpack Preferences DataStore |
| Build System | Gradle Kotlin DSL |
| Dependency Management | Gradle Version Catalog |
| Static Analysis | Detekt |
| Code Style | ktlint |
| Testing | JUnit, AndroidX Test, Compose UI Test |
| Continuous Integration | GitHub Actions |
| Local Database | Room |
| Navigation | Navigation Compose |
| Asynchronous Programming | Kotlin Coroutines, Flow |
| Serialization | Kotlinx Serialization JSON |
| Document Access | Android Storage Access Framework |

## Project Structure

```text
Finora/
├── app/
├── core/
│   ├── common/
│   └── model/
├── domain/
├── data/
├── config/
│   └── detekt/
├── docs/
├── gradle/
└── .github/
```

| Module | Responsibility |
|---|---|
| `:app` | Application entry point, UI, presentation and dependency injection |
| `:core:common` | Shared utilities and common abstractions |
| `:core:model` | Shared models and value objects |
| `:domain` | Business rules and use cases |
| `:data` | Data sources and repository implementations |

The module structure is established. Feature-specific implementations will be introduced incrementally.

## Getting Started

### Prerequisites

- Android Studio compatible with the project's Android Gradle Plugin version.
- JDK 25.
- Android SDK Platform 37 (`android-37.0`).
- Git.
- Android emulator or physical device running Android API 26 or higher.

### Installation

1. Clone the repository using its GitHub clone URL.
2. Open the project in Android Studio.
3. Configure the Gradle JDK.
4. Install the required Android SDK platform.
5. Synchronize the Gradle project.
6. Select a device and run the `app` configuration.

The project uses the Gradle Wrapper. A separate Gradle installation is not required.

## Build and Quality Checks

Run the following commands from the project root.
### Instrumented Tests

Run instrumentation tests using a dedicated test emulator
or a disposable Android device.

> **Warning:** Instrumentation test execution may uninstall
> the target application and remove its local application data.
> Never run instrumentation tests on a device containing
> important financial records.

Recommended local device configuration:

| Device | Purpose |
|---|---|
| Pixel_7 | Development and manual testing |
| Finora_Test | Automated instrumentation testing |

Stop the development emulator before running connected
instrumentation tests.

Only disposable test data should be stored on the
instrumentation testing device.

Verify connected devices before executing instrumentation
tests.

Windows:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

Linux / macOS:

```bash
./gradlew connectedDebugAndroidTest
```

### Windows

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat test
.\gradlew.bat lint
.\gradlew.bat detekt
.\gradlew.bat ktlintCheck
```

### Linux / macOS

```bash
./gradlew assembleDebug
./gradlew test
./gradlew lint
./gradlew detekt
./gradlew ktlintCheck
```

## Continuous Integration

GitHub Actions provides automated build and quality verification.

The CI pipeline runs on pull requests targeting `main`, pushes to `main`, and manual workflow dispatches.

The pipeline verifies:

- Debug APK compilation.
- Unit tests.
- Android Lint.
- Detekt static analysis.
- ktlint code style compliance.

## Engineering Standards

- Clean Architecture and separation of concerns.
- Explicit module responsibilities.
- Centralized dependency version management.
- Automated testing and static analysis.
- Conventional Commits.
- Architecture Decision Records.
- Technical debt tracking.
- Incremental development with logical commits.
- Local validation and self-review before pushing changes.
- Automated continuous integration.

## Documentation

- [Architecture](docs/architecture.md)
- [Technology Baseline](docs/technology-baseline.md)
- [Technical Debt](docs/technical-debt.md)
- [Architecture Decision Records](docs/adr/)
- [Contribution Guidelines](CONTRIBUTING.md)

## Project Status

**Current phase: Core Financial Features**

Finora is under active development and is not yet ready
for production use.

Implemented functionality includes:

- Modular Android architecture.
- Material 3 design system and application navigation.
- Account creation, editing and archiving.
- Category management with predefined categories.
- Income, expense and transfer management.
- Transaction history with combined filters.
- Reactive account balance calculation.
- Currency-aware monetary input and formatting.
- Room persistence with schema version 4.
- Non-destructive database migrations.
- Automated unit and integration testing.
- GitHub Actions continuous integration.
- Reactive financial dashboard.
- Currency-separated total balance and monthly financial summaries.
- Monthly income, expense and net cash flow calculation.
- Active account overview and recent transactions.
- Automatic monthly period and timezone updates.
- Dashboard error handling and retry support.
- Category-based monthly budget management.
- Budget creation, editing and deletion.
- Currency-aware budget planning.
- Reactive budget progress calculation.
- Budget spending and remaining amount tracking.
- Budget warning and exceeded limit indicators.
- Monthly budget navigation.
- Dashboard budget summary integration.
- Budget validation and duplicate prevention.
- Non-destructive Room migration from version 3 to 4.
- Reactive financial analytics and reporting.
- Currency-separated financial analysis.
- Income, expense and net cash flow summaries.
- Savings rate calculation.
- Income and expense category breakdowns.
- Interactive category distribution charts.
- Six-month financial trend visualization.
- Previous-period financial comparisons.
- Preset and custom date range filtering.
- Timezone-aware analytics period boundaries.
- Archived-category historical reporting.
- Shared financial calculation logic between dashboard
  and analytics.
- CSV financial report generation.
- User-selected report destinations through Android
  Storage Access Framework.
- UTF-8 CSV encoding and spreadsheet formula injection
  mitigation.
- Export progress, success and error states.
- Offline financial analytics and local report export.
- Application settings and preferences management.
- Persistent System, Light and Dark appearance modes.
- Reactive application-wide theme management.
- System status and navigation bar theme synchronization.
- Offline preference persistence using Jetpack DataStore.
- Application name and version information.
- Preference reset with explicit user confirmation.
- Financial data isolation from application preferences.
- Settings loading, saving and error states.
- Preference observation retry and recovery.

Transaction management has passed local build, unit test,
static analysis, instrumented test and manual end-to-end
validation.

Financial dashboard validation includes 38 automated tests
and 46 successful manual end-to-end checks covering financial
accuracy, reactive updates, date handling, navigation,
theme compatibility, persistence and offline behavior.

Budget management validation includes 130 successful
automated tests (108 unit tests and 22 instrumentation
tests), 8 successful integration smoke checks and 52
successful manual end-to-end checks.

Financial analytics and reporting validation includes
117 additional unit test cases and 6 additional
instrumentation test cases.

Manual validation includes 109 successful checks:

- 12 analytics UI smoke checks.
- 19 custom date range smoke checks.
- 22 CSV export smoke checks.
- 56 final end-to-end checks.

Validation covers financial accuracy, currency isolation,
date boundaries, reactive updates, category reporting,
interactive charts, period comparisons, CSV generation,
spreadsheet compatibility, navigation, theme compatibility
and offline behavior.

Financial analytics and reporting do not require additional
database migrations, storage permissions or paid services.
Room schema version 4 remains unchanged.

Application settings validation includes 60 additional
unit test cases and 20 additional instrumentation
test cases.

Manual validation includes:

- 10 successful financial data persistence regression checks.
- 24 successful settings UI and navigation smoke checks.
- 64 successful final end-to-end checks.

Validation covers preference persistence, reactive theme
updates, system appearance synchronization, navigation,
application information, reset confirmation, offline
behavior and financial data preservation.

Application settings are persisted independently from
financial records using Jetpack Preferences DataStore.

Resetting application preferences does not reset the
financial database.

Room schema version 4 remains unchanged.

A controlled instrumentation test investigation confirmed
that connected test execution can uninstall the target
application in the local development environment.

Dedicated development and testing emulators are required
to prevent instrumentation-related loss of development data.

Local backup and restore provides:

- Versioned JSON financial backups.
- Consistent financial database snapshots.
- Account, category, transaction and budget preservation.
- Preservation of financial identifiers and relationships.
- Preservation of archived and default records.
- Exact monetary value serialization using minor units.
- Local document creation and selection through the
  Android Storage Access Framework.
- Strict UTF-8 decoding and JSON validation.
- A maximum supported backup file size of 20 MiB.
- Financial relationship and backup version validation.
- Restore previews with financial record counts.
- Explicit confirmation before financial data replacement.
- Atomic database restoration with transaction rollback.
- Protection against duplicate backup and restore actions.
- Backup progress, success and error states.
- Independent application preference preservation.
- Offline backup and restore functionality.

Local backup and restore validation includes:

- 31 successful UI smoke checks.
- 90 successful final manual end-to-end checks.
- Successful automated domain, serialization, repository,
  presentation and Compose UI tests.
- Successful full application regression testing.

Validation covers financial data integrity, backup format
compatibility, destructive action confirmation, malformed
file rejection, file size enforcement, UTF-8 validation,
atomic restoration, lifecycle behavior, financial reporting
accuracy and application preference preservation.

Backup files are not encrypted. Users are responsible for
storing exported files securely.

Restoration replaces existing financial data rather than
merging records.

Application preferences are excluded from the Finora JSON
backup format.

Local backup and restore does not require additional
database migrations, broad storage permissions or paid
services.

Room schema version 4 remains unchanged.

The current automated test inventory includes:

| Test Type | Count |
|---|---:|
| Unit tests | 407 |
| Integration smoke tests | 8 |
| Instrumentation tests | 92 |
| Total | 507 |

Known limitations are documented in the technical debt
register.

## License

Finora is licensed under the MIT License.

Copyright (c) 2026 fleaudie.

See the [LICENSE](LICENSE) file for details.
