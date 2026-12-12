# Technology Baseline

## Overview

This document defines the approved technology baseline
for Finora and its implemented core financial features.

Dependency versions are centrally managed through the Gradle Version Catalog.

## Build Environment

| Component | Version |
|---|---|
| Android Gradle Plugin | 9.4.1 |
| Gradle Wrapper | 9.6.0 |
| Kotlin Plugin | 2.2.10 |
| Compose Compiler Plugin | 2.2.10 |
| Gradle Daemon JVM | 25 |
| CI JDK | Eclipse Temurin 25 |
| Java Source Compatibility | 11 |
| Java Target Compatibility | 11 |
| Kotlin JVM Target (JVM Modules) | 11 |

The Gradle Daemon runs on JVM 25, while the project's explicit Java source and target compatibility settings remain at Java 11.

The Kotlin JVM modules explicitly target JVM 11.

Gradle Daemon JVM requirements are managed through `gradle/gradle-daemon-jvm.properties`.

## Android Configuration

| Component | Value |
|---|---|
| Application ID | com.fleaudie.finora |
| Namespace | com.fleaudie.finora |
| Compile SDK | 37 |
| Target SDK | 37 |
| Minimum SDK | 26 |
| SDK Platform Package | platforms;android-37.0 |
| Version Code | 2 |
| Version Name | 1.0.0 |

The Android SDK package identifier differs from the numeric API level used in the Gradle configuration.

## AndroidX and UI

| Dependency | Version |
|---|---|
| AndroidX Core KTX | 1.19.1 |
| AndroidX Lifecycle | 2.11.1 |
| AndroidX Activity Compose | 1.13.0 |
| Jetpack Compose BOM | 2026.02.01 |
| Material 3 | Managed by Compose BOM |
| Navigation Compose | 2.9.0 |
| AndroidX Hilt | 1.3.0 |

## Dependency Injection

| Component | Version |
|---|---|
| Hilt | 2.61 |
| KSP | 2.3.15 |

## Code Quality

| Component | Version |
|---|---|
| Detekt | 2.0.0-alpha.7 |
| ktlint Gradle Plugin | 14.2.0 |

## Testing

| Component | Version |
|---|---|
| JUnit | 4.13.2 |
| AndroidX Test JUnit | 1.3.0 |
| Espresso | 3.7.0 |
| Compose UI Test | Managed by Compose BOM |

## Continuous Integration

| Component | Configuration |
|---|---|
| Platform | GitHub Actions |
| Runner | ubuntu-latest |
| Java Distribution | Eclipse Temurin |
| Java Version | 25 |
| Job Timeout | 45 minutes |
| Repository Permissions | contents: read |
| Concurrent Runs | Cancel superseded runs |

## Local Persistence

| Component | Version |
|---|---|
| Room | 2.8.4 |
| Database Schema | 4 |
| Room Symbol Processing | KSP |
| Jetpack Preferences DataStore | 1.1.7 |

Room is used for account, category, transaction and
budget persistence.

Database migrations preserve existing financial data.

Jetpack Preferences DataStore is used for persistent
application preferences.

Financial records and application preferences are
stored independently.

Resetting application preferences does not modify
the Room financial database.

## Asynchronous Programming

| Component | Version |
|---|---|
| Kotlin Coroutines | 1.10.2 |
| Kotlin Coroutines Test | 1.10.2 |

Coroutines and Flow are used for asynchronous repository
operations, reactive state and lifecycle-aware
presentation.

## Serialization

| Component | Version |
|---|---|
| Kotlinx Serialization JSON | 1.9.0 |
| Kotlin Serialization Compiler Plugin | 2.2.10 |
| Finora Backup Format | 1 |

Kotlinx Serialization is used for versioned financial
backup encoding and decoding.

Serialization dependencies and compiler plugin versions
are managed through the Gradle Version Catalog.

Dedicated backup DTOs isolate serialization concerns
from domain models.

The Kotlin Serialization compiler plugin follows the
approved Kotlin compiler version.

## Local Document Access

| Component | Configuration |
|---|---|
| Document Access | Android Storage Access Framework |
| Backup Encoding | UTF-8 JSON |
| Backup MIME Type | application/json |
| Maximum Backup Size | 20 MiB |
| Restore Strategy | Atomic financial data replacement |
| Backup Encryption | AES-256-GCM; PBKDF2-HMAC-SHA256 (600,000 iterations) |

Local backup and restore uses platform-provided document
creation and selection APIs.

Broad external storage permissions are not required.

Backup file versions remain independent of Room database
schema versions.

Application preferences are excluded from financial
backup files.

No additional paid infrastructure is required.

## Planned Technologies

Additional technologies will be evaluated when required
by future product functionality, reliability improvements
or production readiness requirements.

All selections must remain compatible with the project's
zero-cost development requirements.

## Dependency Management Policy

- All dependency versions must be centralized in the Gradle Version Catalog.
- Compose dependencies must use BOM-managed versions where applicable.
- Dependency upgrades must be evaluated for compatibility.
- Build, test, lint and static analysis checks must pass after dependency changes.
- Pre-release dependencies must be tracked and evaluated for stability.
- Development infrastructure must remain within zero-cost limits.
- Paid services must not become mandatory project dependencies.

## Sources of Truth

- [Gradle Version Catalog](../gradle/libs.versions.toml)
- [Gradle Wrapper](../gradle/wrapper/gradle-wrapper.properties)
- [Gradle Daemon JVM Configuration](../gradle/gradle-daemon-jvm.properties)
- [Application Build Configuration](../app/build.gradle.kts)
- [CI Workflow](../.github/workflows/ci.yml)

This document must be updated whenever the approved technology baseline changes.

## Release configuration

R8 minification and resource shrinking are enabled. Local release signing uses ignored `keystore.properties` and a private keystore; without these, the release build may be unsigned. No new cryptographic dependency is required.
