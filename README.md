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

## Planned Features

- [ ] Financial dashboard
- [ ] Income and expense tracking
- [ ] Transaction management
- [ ] Account management
- [ ] Budget planning and tracking
- [ ] Financial analytics and reports
- [ ] Application settings
- [ ] Local backup and restore

## Technology Stack

| Category | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose |
| Design System | Material 3 |
| Architecture | Clean Architecture, MVVM, UDF |
| Dependency Injection | Hilt |
| Symbol Processing | KSP |
| Local Database | Room (planned) |
| Preferences | DataStore (planned) |
| Build System | Gradle Kotlin DSL |
| Dependency Management | Gradle Version Catalog |
| Static Analysis | Detekt |
| Code Style | ktlint |
| Testing | JUnit, AndroidX Test, Compose UI Test |
| Continuous Integration | GitHub Actions |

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
- GitHub Flow.
- Pull request-based integration.
- Architecture Decision Records.
- Technical debt tracking.

## Documentation

- [Architecture](docs/architecture.md)
- [Technology Baseline](docs/technology-baseline.md)
- [Technical Debt](docs/technical-debt.md)
- [Architecture Decision Records](docs/adr/)
- [Contribution Guidelines](CONTRIBUTING.md)

## Project Status

**Current phase: Project Foundation**

Finora is under active development and is not yet ready for production use.

The initial foundation includes:

- Modular Gradle project structure.
- Centralized dependency management.
- Hilt dependency injection.
- Initial domain models and use cases.
- Unit testing infrastructure.
- Static analysis and code style tools.
- Automated CI pipeline.

## License

Finora is licensed under the MIT License.

Copyright (c) 2026 fleaudie.

See the [LICENSE](LICENSE) file for details.
