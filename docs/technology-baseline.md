# Technology Baseline

## Overview

This document defines the approved technology baseline for Finora at the Project Foundation stage.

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
| Version Code | 1 |
| Version Name | 0.1.0-alpha |

The Android SDK package identifier differs from the numeric API level used in the Gradle configuration.

## AndroidX and UI

| Dependency | Version |
|---|---|
| AndroidX Core KTX | 1.19.1 |
| AndroidX Lifecycle | 2.11.1 |
| AndroidX Activity Compose | 1.13.0 |
| Jetpack Compose BOM | 2026.02.01 |
| Material 3 | Managed by Compose BOM |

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

## Planned Technologies

The following technologies are part of the product architecture but are not yet included in the dependency baseline:

- Room
- DataStore

Their versions will be selected and validated when their implementation tasks begin.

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
