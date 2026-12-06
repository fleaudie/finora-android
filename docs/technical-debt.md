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
| FIN-004-TD001 | ISO 4217 currency validation | Open |
| FIN-004-TD002 | Currency-specific decimal precision | Open |

### Resolution Notes

- TD001: Introduce appropriate currency code validation.
- TD002: Define monetary precision and rounding rules for supported currencies.

These items must be evaluated before introducing production financial transaction functionality.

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

## Repository Governance

| ID | Description | Status |
|---|---|---|
| SG-001 | Branch protection enforcement is limited by the current GitHub plan and repository visibility | Accepted |

Manual governance remains mandatory.

See [ADR-002](adr/0002-branch-protection-and-governance.md).

## Technical Debt Management Policy

- Record newly identified technical debt.
- Preserve existing identifiers.
- Document the reason for deferring improvements.
- Review technical debt during sprint closure and planning.
- Resolve financial correctness and security risks before production use.
- Do not introduce paid dependencies solely to resolve technical debt.
- Update the register when an item is resolved.
- Reference the relevant issue or pull request when available.

## Resolved Items

No items have been recorded as resolved at the initial documentation stage.
