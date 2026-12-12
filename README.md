# Finora

**Offline-first personal finance management for Android.**

![Version](https://img.shields.io/badge/version-1.0.0-blue) ![Platform](https://img.shields.io/badge/platform-Android-green) ![Min SDK](https://img.shields.io/badge/minSdk-26-blue) ![License](https://img.shields.io/badge/license-MIT-blue)

Finora is a native Android portfolio project for managing accounts, transactions and budgets without a mandatory cloud service. It demonstrates modular architecture, reactive UI, financial correctness and local data protection.

## Features

- Account and category management, income, expenses and transfers.
- Transaction history with combined filters.
- Financial dashboard with currency-separated balances and monthly summaries.
- Monthly category budgets with progress and limit indicators.
- Analytics with category charts, trends, period comparisons and CSV export.
- System, light and dark themes with persistent preferences.
- Password-encrypted financial backups, restore preview and atomic replacement.
- Offline Room persistence with non-destructive migrations (schema 4).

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

## Architecture

Clean Architecture, MVVM and unidirectional data flow separate presentation, business rules and persistence.

| Module | Responsibility |
|---|---|
| `:app` | Compose UI, ViewModels, navigation, dependency injection and backup document orchestration |
| `:core:model` | Shared domain models and monetary value objects |
| `:core:common` | Shared utilities and abstractions |
| `:domain` | Business rules, use cases and repository contracts |
| `:data` | Room, DataStore, serialization and repository implementations |

Monetary values use integer minor units and currency-specific precision. BigInteger intermediates and atomic write validation protect account balances against overflow. Unrepresentable budget amounts are displayed as unavailable.

## Privacy and backup

New backups use AES-256-GCM with password-derived keys (PBKDF2-HMAC-SHA256, 600,000 iterations). The password is required to restore encrypted backups; there is no password recovery service. Legacy plaintext backups remain importable and are not authenticated. Restore replaces financial records after explicit confirmation; preferences are excluded. The file limit is 20 MiB, including the encrypted envelope.

Android platform backup is disabled and explicit exclusion rules are configured. Device manufacturer behavior and external document providers may vary. The local database itself is not encrypted by Finora; CSV exports are plaintext. Keep exported files and passwords secure.

## Build and test

Requirements: Android Studio, JDK 25, Android SDK `android-37.0`, and an API 26+ device or emulator. Clone the repository, open it in Android Studio and synchronize Gradle.

```powershell
.\gradlew.bat assembleDebug test lint ktlintCheck detekt
.\gradlew.bat :app:connectedDebugAndroidTest :data:connectedDebugAndroidTest
```

Use a disposable emulator for instrumentation tests: test execution may uninstall the app and erase its local data. GitHub Actions runs debug builds, unit tests and static checks.

## Release

Version 1.0.0 (version code 2) enables R8 minification and resource shrinking. See [release instructions](docs/release.md) for signing and APK verification. The release smoke test was reported successful (12/12); this is a portfolio release, not a claim of independent security certification or exhaustive device coverage.

## Documentation

- [Architecture](docs/architecture.md)
- [Technology baseline](docs/technology-baseline.md)
- [Technical debt and known limitations](docs/technical-debt.md)
- [Architecture decision records](docs/adr/)
- [Release instructions](docs/release.md)
- [Contribution guidelines](CONTRIBUTING.md)

## License

[MIT](LICENSE) — Copyright (c) 2026 fleaudie.
