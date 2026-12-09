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

| ID | Description | Priority | Status |
|---|---|---|---|
| TD-001 | KSP incremental compilation snapshot instability | Medium | Open |
| TD-002 | Non-atomic account and transaction Flow snapshots | High | Open |
| TD-003 | Balance overflow prevention during writes | High | Open |
| TD-004 | Reactive observation recovery after upstream failures | Medium | Open |
| TD-005 | Deprecated Compose icon references | Low | Open |
| TD-006 | Financial aggregation scalability | Medium | Open |
| TD-007 | End-to-end monthly rollover test coverage | Low | Open |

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

Status: In Progress.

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

### TD-007: Monthly Rollover Test Coverage

Automated tests verify monthly period transitions,
year transitions and timezone changes.

Financial summary tests verify monthly transaction
filtering independently.

An integration test that verifies automatic financial
summary recalculation during a live month transition
remains to be implemented.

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
