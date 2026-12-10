# ADR-007: Application Settings and Theme Management

## Status

Accepted

## Date

2026-12-10

## Context

Finora requires persistent application preferences
and user-controlled appearance configuration.

Application preferences must remain available offline
and independent from financial data persistence.

The implementation must preserve existing architecture,
module boundaries, reactive state management and
zero-cost development requirements.

Resetting application preferences must not modify
financial records.

## Decision

- Use Jetpack Preferences DataStore for application
  preference persistence.
- Define platform-independent ApplicationSettings and
  ThemeMode models.
- Define a SettingsRepository contract in the domain
  layer.
- Implement preference observation, theme updates and
  reset operations through dedicated use cases.
- Provide a singleton DataStore instance using Hilt.
- Persist theme modes using their enum names.
- Use SYSTEM as the default and unknown-value fallback.
- Expose application settings through Kotlin Flow.
- Implement settings presentation using MVVM and
  Unidirectional Data Flow.
- Use a dedicated AppThemeViewModel for global theme
  observation.
- Resolve SYSTEM appearance using the Android system
  theme.
- Apply the resolved appearance at the application root.
- Synchronize system bar appearance with the resolved
  application theme.
- Retry recoverable theme observation IO failures
  with a one-second delay.
- Provide explicit retry for settings read failures.
- Require user confirmation before resetting preferences.
- Keep preference storage independent from Room.
- Preserve Room schema version 4.
- Obtain application version information from Android
  package metadata.
- Register Settings as a top-level navigation destination.
- Separate development and instrumentation testing
  environments.

## Rationale

Preferences DataStore provides asynchronous and reactive
persistence for lightweight application configuration.

Using a repository contract keeps persistence details
outside the domain layer.

Independent global theme observation allows appearance
changes to propagate throughout the application without
depending on the settings destination lifecycle.

Separating application preferences from financial
persistence reduces the risk of unintended financial
data modification.

Explicit reset confirmation prevents accidental
preference changes.

Dedicated instrumentation environments protect manual
development records from test APK installation and
cleanup behavior.

## Consequences

### Positive

- Persistent offline application preferences.
- Reactive application-wide appearance management.
- Independent and testable settings business logic.
- Explicit preference reset confirmation.
- Financial database isolation.
- Recoverable settings IO error handling.
- No additional Room migrations.
- No additional Android permissions.
- No mandatory paid services.

### Trade-offs

- The default SYSTEM theme may be briefly displayed
  before persisted preferences are loaded.
- Settings and global theme presentation maintain
  separate observation lifecycles.
- Additional DataStore error recovery coverage is
  required.
- Device-specific system bar behavior requires
  compatibility validation.
- Separate development and testing emulators require
  additional local storage and environment management.

## Validation

Application settings development introduces:

- 60 additional unit test cases.
- 20 additional instrumentation test cases.
- 10 successful financial data persistence regression
  checks.
- 24 successful settings UI and navigation smoke checks.
- 64 successful final end-to-end checks.

Validation covers preference persistence, reactive theme
updates, system appearance synchronization, reset
confirmation, navigation, error handling, offline
behavior and financial data preservation.

A controlled instrumentation test investigation confirmed
that connected test execution uninstalled the target
application in the local development environment.

The observed application removal explains the loss of
local development data during that controlled experiment.

The exact internal Gradle cleanup step was not separately
identified.

Dedicated testing emulators are required to prevent
recurrence of instrumentation-related development data
loss.

## Review Conditions

Reevaluate this decision when introducing:

- Additional application preferences.
- Preference schema evolution.
- Local backup and restore.
- Startup appearance optimization.
- Advanced accessibility configuration.
- Multi-device preference synchronization.
- Automated instrumentation device safety checks.
- Production reliability hardening.

## Related Documents

- [Architecture](../architecture.md)
- [Technology Baseline](../technology-baseline.md)
- [Technical Debt Register](../technical-debt.md)
