# Technical Debt Register

## Purpose

This document tracks known technical limitations, deferred improvements, and engineering risks.

Technical debt must remain visible, traceable, and subject to periodic review.

## Status Definitions

| Status | Description |
|---|---|
| Open | Identified and unresolved |
| In Progress | Resolution is being implemented |
| Resolved | Resolution has been implemented and validated |
| Accepted | Limitation is intentionally accepted and documented |

## FIN-003 — Gradle Version Catalog

| ID | Description | Status |
|---|---|---|
| FIN-003-F005 | Release optimization requires further evaluation | Open |
| FIN-003-F012 | Native library stripping warning related to missing NDK tooling | Open |
| FIN-003-F014 | Deferred dependency update recommendations | Open |
| FIN-003-F015 | Seven unused template color resources | Open |
| FIN-003-F016 | Redundant manifest label | Open |

### Resolution Notes

- F005: Review release optimization before production distribution.
- F012: Investigate native library stripping requirements and tooling.
- F014: Evaluate dependency updates through dedicated maintenance tasks.
- F015: Remove unused resources during project cleanup.
- F016: Remove the redundant manifest label during project cleanup.

## FIN-004 — Initial Module Structure

| ID | Description | Status |
|---|---|---|
| FIN-004-TD001 | ISO 4217 currency validation | In Progress |
| FIN-004-TD002 | Currency-specific decimal precision | In Progress |

### Resolution Notes

- TD001: Account and transaction use cases perform currency
  validation using java.util.Currency. Transaction validation
  rejects currencies without supported fractional precision.
  Centralized validation across all monetary entry points
  remains incomplete.

- TD002: Money uses integer minor units. Monetary input and
  formatting respect currency-specific fractional digits.
  Unsupported precision is rejected rather than silently
  rounded. Comprehensive monetary policy and future
  conversion rounding rules remain to be defined.

Both items have been partially addressed during core
financial feature development.

Remaining financial correctness requirements must be
resolved before production use.

## FIN-006 — Code Quality

| Description | Status |
|---|---|
| Detekt pre-release dependency usage | Open |
| Gradle 10 compatibility and deprecation warnings | Open |
| JVM compatibility considerations | Open |

### Resolution Notes

- Monitor Detekt stable releases and evaluate migration compatibility.
- Investigate Gradle deprecation warnings before upgrading to Gradle 10.
- Verify JVM compatibility when updating build tools and dependencies.

## Core Financial Features

| ID | Description | Priority | Status      |
|---|---|---|-------------|
| TD-001 | KSP incremental compilation snapshot instability | Medium | Open        |
| TD-002 | Non-atomic account and transaction Flow snapshots | High | Open        |
| TD-003 | Balance overflow prevention during writes | High | Open        |
| TD-004 | Reactive observation recovery after upstream failures | Medium | In Progress |
| TD-005 | Deprecated Compose icon references | Low | Open        |
| TD-006 | Financial aggregation scalability | Medium | Open        |
| TD-007 | End-to-end monthly rollover test coverage | Low | Open        |
| TD-008 | Dashboard-to-budget period navigation consistency | Low | Open |
| TD-009 | Budget progress overflow isolation | High | Open |
| TD-010 | Budget screen process death state restoration | Low | Open |
| TD-011 | Budget repository concurrency and reactive integration coverage | Medium | Open |
| TD-012 | Analytics process death state restoration | Low | Open |
| TD-013 | CSV export lifecycle and pending report restoration | Medium | Open |
| TD-014 | CSV export failure cleanup and partial document handling | Medium | Open |
| TD-015 | External document provider integration coverage | Medium | Open |
| TD-016 | Initial theme startup consistency | Low | Open |
| TD-017 | Settings observation failure recovery coverage | Medium | Open |
| TD-018 | Instrumentation device isolation enforcement | High | In Progress |
| TD-019 | Theme and system bar compatibility coverage | Low | Open |
| TD-020 | Backup encryption and authenticity | High | Open |
| TD-021 | Backup memory consumption and scalability | Medium | Open |
| TD-022 | Backup lifecycle and process death recovery | Medium | Open |
| TD-023 | Backup format evolution and compatibility | Medium | Open |
| TD-024 | Kotlinx Serialization IDE diagnostics | Low | Open |
| TD-025 | Android platform backup privacy configuration | High | Open |
| TD-026 | Backup validation hardening | High | Open |

### TD-001: KSP Snapshot Instability

Incremental compilation occasionally fails because
classpath snapshot records become inconsistent.

Current workaround:

1. Stop Gradle daemons.
2. Clean project build outputs.
3. Rebuild without configuration cache and build cache.

Permanent resolution requires investigation of build tool
compatibility and incremental processing behavior.

The issue occurred again during financial dashboard
development.

Stopping Gradle daemons and cleaning project build outputs
restored successful compilation and testing.

The underlying cause remains unresolved.

The issue occurred again during budget management
development after dependency injection module changes.

Stopping Gradle daemons, cleaning project build outputs
and rebuilding without build and configuration caches
restored successful compilation.

The underlying cause remains unresolved.

Financial analytics development reproduced the incremental
KSP snapshot inconsistency after successful clean builds.

Repeated cache cleanup did not provide a durable
resolution.

The current temporary mitigation is:

```properties
ksp.incremental=false
```
Incremental KSP processing remains disabled while Gradle
configuration caching remains enabled.

The workaround may increase symbol processing and
incremental build duration.

The underlying cause has not been conclusively identified.

Reevaluate the workaround after compatible KSP, Kotlin
or Gradle updates.

Resolution requires successful repeated builds with
incremental KSP processing enabled, including builds
after source changes.

Status remains Open.


### TD-002: Reactive Snapshot Consistency

Account balances are calculated by combining independent
account and transaction repository flows.

Concurrent updates may temporarily expose data from
different database snapshots.

Calculation failures are isolated per account, but this
does not guarantee atomic snapshot consistency.

Evaluate a consistent database-backed observation
strategy before production use.

Financial dashboard development introduced shared account
balance calculation and reused the same transaction
collection for dashboard financial summaries.

This reduces calculation-level inconsistencies but does
not guarantee atomic account and transaction snapshots.

Budget management introduces an additional combination
of independent budget and transaction repository flows.

Budget progress may temporarily reflect records from
different database snapshots.

Evaluate a shared atomic observation strategy across
account balances, dashboard summaries and budget progress.

```markdown
Financial analytics combines independently observed
transaction and category collections.

These observations are not guaranteed to represent the
same atomic database snapshot.

Missing category metadata is handled without excluding
historical financial transactions.

Evaluate consistent transactional observation across
financial features.
```
Status remains Open.


### TD-003: Balance Overflow Prevention

BigInteger prevents intermediate arithmetic overflow.

Results outside Long limits are reported as unavailable,
and the observation flow remains operational.

However, persistence operations do not currently prevent
all writes that could produce unrepresentable balances.

Evaluate atomic financial validation during transaction
and account writes before production use.

Dashboard financial summaries also use BigInteger for
intermediate arithmetic.

Unrepresentable aggregate values are displayed as
unavailable without terminating the dashboard observation.

Write-time overflow prevention remains unresolved.

Budget progress calculations use BigInteger for
intermediate arithmetic and exact conversion to Long
for monetary results.

Unrepresentable spending or remaining amounts may
produce a budget observation error.

Atomic write-time financial validation remains
incomplete.

Financial analytics introduces shared cash flow calculation
using BigInteger intermediate arithmetic.

Unrepresentable monetary results are isolated and
represented as unavailable values.

Category breakdowns, monthly trends and period comparisons
preserve the unavailable monetary result representation.

CSV reports represent unavailable monetary values using
empty fields.

Write-time financial overflow prevention remains
unresolved.

Status remains Open.

### TD-004: Observation Recovery

ViewModels expose error states when repository observation
fails.

Some upstream Flow failures terminate the active
subscription without automatic recovery.

Financial dashboard development introduced explicit retry
support in DashboardViewModel.

Retry behavior is covered by automated tests, including
successful recovery and repeated observation failures.

Equivalent recovery behavior across other affected
ViewModels remains to be evaluated.

BudgetViewModel and DashboardBudgetViewModel introduce
explicit observation error states and manual retry
support.

Dashboard budget observation recovery is covered by
automated tests.

Recovery behavior across remaining affected ViewModels
requires further evaluation.

AnalyticsViewModel introduces explicit error states and
manual retry support for reactive financial observation.

Automated tests cover analytics observation failure and
successful retry.

Automatic recovery and consistent observation behavior
across all affected ViewModels remain to be evaluated.

Application settings introduces explicit retry support
for recoverable preference observation failures.

Global theme observation automatically retries IO
failures while retaining the current theme state.

Settings presentation exposes read errors and allows
the user to retry observation.

Additional recovery coverage remains necessary for
failures occurring after successful initial observation.

See TD-017 for settings-specific recovery limitations.

Status remains In Progress.

### TD-005: Deprecated Compose Icons

Some category icons use deprecated non-auto-mirrored
Material icon references.

Replace them with supported alternatives during UI
maintenance and verify right-to-left layout behavior.

### TD-006: Financial Aggregation Scalability

Dashboard summaries and account balances are derived
from observed financial records.

Calculation and memory costs may increase with large
transaction histories.

Benchmark representative transaction volumes before
introducing database-level aggregation, caching or
incremental calculation strategies.

No premature optimization is required.

Budget progress currently observes the complete
transaction collection and calculates progress for
each budget in the selected month.

Dashboard and budget management observations may
perform overlapping calculations.

Benchmark representative budget counts and transaction
history sizes before introducing database-level
aggregation or shared calculation caching.

Financial analytics observes the complete transaction
and category collections.

Financial summaries, category breakdowns, monthly trends
and period comparisons are recalculated when relevant
observed data changes.

Computation is performed outside the main UI thread.

However, processing and memory costs may increase with
large transaction histories and multiple currencies.

Benchmark representative datasets before introducing:

- Database-level aggregation.
- Period-bounded repository queries.
- Shared financial aggregation caching.
- Incremental analytics calculation.

Preserve financial accuracy and reactive behavior when
introducing optimizations.

Status remains Open.

### TD-007: Monthly Rollover Test Coverage

Automated tests verify monthly period transitions,
year transitions and timezone changes.

Financial summary tests verify monthly transaction
filtering independently.

An integration test that verifies automatic financial
summary recalculation during a live month transition
remains to be implemented.

Financial analytics includes automated coverage for
calendar-month boundaries, custom periods, leap years,
timezone conversion and daylight saving transitions.

Analytics period selection is maintained in ViewModel
state.

Automatic live month rollover, midnight date preset
refresh and timezone change handling require further
evaluation.

Add integration coverage for long-running analytics
sessions across calendar and timezone boundaries.

Status remains Open.

### TD-008: Budget Period Navigation Consistency

Dashboard budget summaries use the selected dashboard
period.

Opening the budget management screen currently initializes
its selected month independently.

Pass the selected dashboard month through navigation
arguments to preserve reporting context.

Validate navigation across month and year boundaries.

### TD-009: Budget Progress Overflow Isolation

Budget progress uses BigInteger for intermediate
financial calculations.

However, spending and remaining amounts must fit within
the Long-based Money representation.

An unrepresentable result may terminate the current
budget observation and affect other budgets in the same
collection.

Evaluate per-budget calculation failure isolation and
an explicit unavailable monetary result representation.

Resolve before production use.

### TD-010: Budget Process Death State Restoration

Budget presentation state is maintained by ViewModels.

Configuration changes preserve the active ViewModel
state, but process death restoration is not currently
guaranteed.

Evaluate SavedStateHandle for restoring selected months
and appropriate unsaved form state.

Add process recreation test coverage.

### TD-011: Budget Repository Integration Coverage

Budget repository tests validate persistence,
validation, uniqueness and database constraints.

Reactive behavior is covered by domain and presentation
unit tests using fake repositories.

Continuous Room Flow invalidation behavior and
concurrent duplicate budget writes require additional
integration test coverage.

Verify concurrent persistence operations and reactive
updates against the real Room implementation.

### TD-012: Analytics Process Death State Restoration

Analytics period and currency selection are maintained
in ViewModel state.

Configuration changes preserve active ViewModel state,
but process death restoration is not guaranteed.

Evaluate SavedStateHandle for restoring the selected
reporting period and currency.

Validate restored values against available financial data.

Add process recreation test coverage.

Priority: Low.

Status: Open.

### TD-013: CSV Export Lifecycle and Pending Report Restoration

AnalyticsExportViewModel captures a pending financial
report snapshot before launching Android document
creation.

The snapshot is currently retained in memory.

Process death while the document creation flow is active
may result in the pending report being lost.

The activity result launcher is associated with the
export presentation component.

Evaluate stable launcher ownership and lifecycle behavior
during navigation, recomposition and process recreation.

Avoid persisting sensitive report contents unnecessarily.

Provide explicit recovery or cancellation feedback when
an interrupted export cannot be resumed safely.

Add lifecycle and process recreation test coverage.

Priority: Medium.

Status: Open.

### TD-014: CSV Export Failure Cleanup and Partial Document Handling

CSV reports are written directly to user-selected
documents through Android ContentResolver.

An IO failure, cancellation or interrupted process may
leave an empty or partially written destination document.

Expected export failures are represented through
AnalyticsExportState.Error.

Automatic cleanup of incomplete destination documents
is not currently guaranteed.

Evaluate safe cleanup and temporary document strategies
without risking deletion of existing user files.

Document provider capabilities and permissions must be
respected.

Add interrupted write, cancellation and partial write
test coverage.

Local backup creation introduces an equivalent
document write failure scenario.

A failed JSON backup write may leave an empty or
incomplete document at the selected destination.

The current backup error message informs the user
that an incomplete file may remain.

Evaluate a shared document failure cleanup strategy
for CSV exports and JSON backups.

Document provider capabilities must be considered
before attempting automatic deletion or replacement
of failed output documents.

Priority: Medium.

Status: Open.

### TD-015: External Document Provider Integration Coverage

CSV report generation and export ViewModel behavior are
covered by automated test cases.

Android file writer instrumentation tests target
application-owned temporary files through ContentResolver.

Manual validation covers the Android Storage Access
Framework document creation flow.

Additional automated coverage is required for external
document providers.

Evaluate:

- Content URI permission failures.
- Unavailable document providers.
- Null output streams.
- Provider-specific write and truncation behavior.
- Interrupted document creation.
- Destination selection cancellation.
- Export lifecycle changes.
- Partial document cleanup.

Verify behavior without requiring paid services or
external user accounts.

Local backup and restore extends document provider
integration requirements to both document creation
and document reading.

Additional compatibility validation should cover:

- Provider-specific MIME type declarations.
- Document read and write permission failures.
- Unavailable or disconnected document providers.
- Interrupted input and output streams.
- Large document handling.
- Provider-specific document replacement behavior.
- Temporary URI permission lifecycle.

The current implementation validates backup content
independently of provider MIME type declarations.

Priority: Medium.

Status: Open.

### TD-016: Initial Theme Startup Consistency

AppThemeViewModel initially exposes ThemeMode.SYSTEM
while persisted application preferences are being loaded.

Users with an explicit LIGHT or DARK preference may
briefly observe the system appearance during application
startup.

Evaluate startup theme initialization and splash screen
coordination.

Avoid blocking the main thread or introducing synchronous
preference reads.

Add cold startup appearance validation.

Priority: Low.

Status: Open.

### TD-017: Settings Observation Failure Recovery Coverage

SettingsViewModel exposes recoverable preference read
errors and supports explicit retry.

AppThemeViewModel automatically retries IO observation
failures with a one-second delay.

Initial observation failures and successful recovery
are covered by automated tests.

Additional coverage is required for:

- IO failures after successful initial observation.
- Repeated observation failures.
- Recovery during application lifecycle changes.
- Preference file corruption handling.
- Cancellation during preference operations.
- Long-running retry behavior.

Evaluate recovery strategies without silently deleting
user preferences.

Priority: Medium.

Status: Open.

### TD-018: Instrumentation Device Isolation Enforcement

Local development data loss was investigated during
application settings development.

A controlled connectedDebugAndroidTest execution
confirmed that the target application was uninstalled
after test completion.

The application package and its private database
directory were no longer accessible through ADB.

The test did not execute financial data deletion
operations.

Development and instrumentation testing environments
must remain separate.

Current mitigation:

- Use Pixel_7 for development and manual testing.
- Use a dedicated Finora_Test emulator for
  instrumentation testing.
- Stop the development emulator before connected
  instrumentation test execution.
- Store disposable data only on test devices.
- Verify connected devices before executing tests.

Automated enforcement is not currently implemented.

Evaluate a local test execution script or Gradle
preflight validation that prevents instrumentation
execution against protected development devices.

Previously lost development records were not restored.

Priority: High.

Status: In Progress.

### TD-019: Theme and System Bar Compatibility Coverage

Application appearance supports SYSTEM, LIGHT and DARK
modes.

MainActivity synchronizes status bar and navigation
bar appearance with the resolved application theme.

Manual validation covers the current development
emulator configuration.

Additional compatibility coverage is required for:

- Supported Android API levels.
- Gesture navigation.
- Three-button navigation.
- Different screen sizes.
- System contrast enforcement.
- Accessibility font scaling.
- Activity recreation.
- Device-specific system bar behavior.

Priority: Low.

Status: Open.

### TD-020: Backup Encryption and Authenticity

The current JSON backup format stores financial
information without encryption or cryptographic
authentication.

Users receive an explicit warning about unencrypted
backup files.

Backup content validation protects financial
relationships but does not establish the authenticity
of a backup file.

Evaluate an encrypted and authenticated backup format
with a documented key management and recovery strategy.

Avoid custom cryptographic implementations.

Review before production distribution.

Priority: High.

Status: Open.

### TD-021: Backup Memory Consumption and Scalability

The backup implementation enforces a maximum file
size of 20 MiB.

Snapshot creation, JSON serialization, UTF-8 conversion
and restoration currently use in-memory representations.

Peak memory consumption may exceed the encoded
document size.

Evaluate:

- Large financial datasets.
- Peak memory allocation.
- Low-memory Android devices.
- Serialization and restoration performance.
- Streaming or bounded processing alternatives.

The current file size limit provides an initial
resource consumption safeguard.

Priority: Medium.

Status: Open.

### TD-022: Backup Lifecycle and Process Death Recovery

Backup operations are coordinated through
BackupViewModel and viewModelScope.

The validated restore preview is retained in
presentation memory.

Pending previews are not restored after process death.

A cancelled or interrupted backup write may leave an
incomplete output document.

Room transaction boundaries protect against partial
database restoration.

Evaluate operation recovery, navigation behavior,
process death handling and temporary document
permission lifecycle.

Do not automatically resume destructive restoration
without explicit user confirmation.

Priority: Medium.

Status: Open.

### TD-023: Backup Format Evolution and Compatibility

The current financial backup format uses version 1.

Unsupported format versions are rejected.

Future financial model changes may require explicit
backup format migration strategies.

Evaluate:

- Backward-compatible backup decoding.
- Version-specific serialization DTOs.
- Explicit format migration.
- Historical backup compatibility fixtures.
- Compatibility between backup versions and Room
  database schema versions.

Backup format evolution must remain independent of
physical database migration implementation.

Priority: Medium.

Status: Open.

### TD-024: Kotlinx Serialization IDE Diagnostics

Android Studio reports serialization opt-in diagnostics
for backup serialization DTO declarations.

The Kotlin serialization compiler plugin and runtime
dependencies are configured through the Gradle Version
Catalog.

Command-line Kotlin compilation, application builds
and serialization tests have completed successfully.

The underlying IDE diagnostic cause has not been
confirmed.

Evaluate Android Studio Kotlin analysis compatibility,
compiler plugin integration and IDE synchronization.

Do not introduce unnecessary InternalSerializationApi
opt-in annotations or suppressions solely to hide
unverified IDE diagnostics.

Priority: Low.

Status: Open.

### TD-025: Android Platform Backup Privacy Configuration

The Android application manifest currently enables
platform-managed backup.

The backup_rules.xml and data_extraction_rules.xml
files retain template backup configuration.

This platform-managed mechanism is separate from the
Finora JSON backup feature.

Financial database and application preference files
may be eligible for platform-managed backup or device
transfer depending on Android version and configuration.

An explicit production backup privacy policy has not
yet been established.

Evaluate:

- Android Auto Backup eligibility.
- Cloud backup exclusion requirements.
- Device-to-device transfer behavior.
- Financial database file exclusions.
- Application preference backup policy.
- Android API level compatibility.
- Device manufacturer-specific behavior.

Resolve the platform backup privacy policy before
production distribution.

Priority: High.

Status: Open.

### TD-026: Backup Validation Hardening

Backup validation currently covers format metadata,
financial identifiers, currency codes, transaction
relationships and budget constraints.

The initial implementation does not establish
exhaustive protection against every adversarial or
pathological backup document.

Evaluate additional coverage for:

- Duplicate JSON property names.
- Excessively nested JSON structures.
- Extreme financial values.
- Aggregate monetary overflow.
- Pathological record counts.
- Invalid or extreme temporal values.
- Additional domain invariant violations.
- Resource exhaustion during decoding and validation.

Financial correctness and resource safety must be
preserved when processing untrusted backup files.

Review before production distribution.

Priority: High.

Status: Open.

## Repository Governance

| ID | Description | Status |
|---|---|---|
| SG-001 | Branch protection enforcement is limited by the current GitHub plan and repository visibility | Accepted |

Manual validation and self-review remain mandatory under
the revised solo development workflow.

See [ADR-002](adr/0002-branch-protection-and-governance.md).

## Technical Debt Management Policy

- Record newly identified technical debt.
- Preserve historical technical debt identifiers.
- Document the reason for deferring improvements.
- Review technical debt at meaningful feature milestones.
- Resolve financial correctness and security risks before production use.
- Do not introduce paid dependencies solely to resolve technical debt.
- Update the register when an item is resolved.
- Reference relevant commits, issues or pull requests
  when available.

## Resolved Items

No items have been recorded as resolved at the initial documentation stage.
