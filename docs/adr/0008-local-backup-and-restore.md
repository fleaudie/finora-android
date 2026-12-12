# ADR-008: Local Backup and Restore

## Status

Accepted; encryption and platform privacy policy updated by [ADR-009](0009-release-hardening.md).

## Date

2026-12-10

## Context

Finora requires a user-controlled mechanism for
preserving and restoring locally stored financial data.

The solution must preserve financial integrity,
support offline operation and remain compatible with
the existing modular architecture.

Financial backup operations must not modify
application preferences.

The implementation must remain compatible with
zero-cost development requirements and must not require
mandatory external services.

## Decision

Implement a versioned JSON financial backup format
using Kotlinx Serialization.

Use dedicated serialization DTOs to isolate
serialization concerns from domain models.

Introduce BackupRepository and BackupCodec contracts
in the domain layer.

Use Room transactions to create consistent financial
snapshots and atomically replace financial records.

Use the Android Storage Access Framework for
user-controlled document creation and selection.

The backup format includes accounts, categories,
transactions and budgets.

Application preferences are excluded.

The initial backup format identifier is finora-backup
and the initial format version is 1.

Backup format versions are independent of Room database
schema versions.

Backup files use UTF-8 JSON encoding and are limited
to 20 MiB.

Restore operations use replacement semantics rather
than record merging.

Require complete backup validation and explicit user
confirmation before financial data replacement.

Retain the validated restore preview in presentation
memory until confirmation or cancellation.

Preserve financial identifiers, monetary minor units,
currency codes, relationships, timestamps and record
flags.

Exported backup files are not encrypted in the initial
implementation.

Users must receive a clear warning about the sensitive
nature of backup files.

## Alternatives Considered

### Raw SQLite Database Export

Exporting the physical Room database was considered.

This approach introduces coupling to the database
schema, SQLite implementation details and database
file lifecycle management.

A logical backup format provides clearer validation
boundaries and independent format evolution.

Raw database export was not selected.

### Cloud Backup Service

An application-managed cloud backup service would
introduce additional infrastructure, authentication,
privacy and operational responsibilities.

It would also conflict with the current requirement
for a fully offline-capable backup mechanism.

Application-managed cloud backup was deferred.

### Merge-Based Restoration

Merging backup records with existing financial data
would require conflict resolution, identifier
reconciliation and additional financial consistency
rules.

Atomic replacement provides more predictable
restoration semantics for the initial implementation.

Merge-based restoration was deferred.

### Encrypted Backup Format

Encrypted backups would provide additional protection
for exported financial information.

However, encryption requires an explicit key management,
password recovery and format compatibility strategy.

Encryption was deferred and recorded as a production
readiness consideration.

## Rationale

A logical JSON backup format separates portable
financial records from physical database storage.

Dedicated serialization DTOs preserve domain model
independence.

Room transactions provide consistent snapshot creation
and atomic database restoration.

Strict validation reduces the risk of invalid financial
relationships being introduced during restoration.

Explicit confirmation protects against unintended
financial data replacement.

The Storage Access Framework avoids broad storage
permissions and allows users to select document
locations.

Separating financial records from application
preferences preserves the existing persistence
responsibilities.

## Consequences

### Positive

- User-controlled financial data portability.
- Offline backup and restoration.
- Consistent financial snapshots.
- Atomic database replacement.
- Database rollback on restoration failure.
- Explicit destructive action confirmation.
- Independent backup format evolution.
- Preserved financial identifiers and relationships.
- Testable domain and presentation responsibilities.
- No additional Room migrations.
- No broad storage permissions.
- No mandatory paid services.

### Trade-offs

- Exported backup files are not encrypted or authenticated.
- Restoration replaces existing financial data.
- Backup merging is not supported.
- JSON processing introduces memory overhead.
- Document provider write failures may leave
  incomplete files.
- Pending restore previews are lost after process death.
- Document provider compatibility requires ongoing
  validation.
- Future backup versions may require explicit format
  migration support.

## Validation

Validation includes:

- Backup model and domain unit tests.
- Financial relationship validation tests.
- JSON serialization and invalid input tests.
- Backup use case tests.
- Room snapshot and restoration tests.
- Atomic restoration rollback tests.
- Backup ViewModel unit tests.
- Compose backup UI instrumentation tests.
- 31 successful UI smoke checks.
- 90 successful final manual end-to-end checks.
- Successful full automated regression testing.
- Successful build, lint, ktlint and Detekt checks.

Validation covers financial data integrity, backup
creation, restoration confirmation, invalid file
rejection, file size enforcement, financial feature
regression and application preference preservation.

Room schema version 4 remains unchanged.

## Review Conditions

Reevaluate this decision when introducing:

- Encrypted or authenticated backups.
- Backup format version migration.
- Backup merging.
- Large financial datasets.
- Scheduled backup operations.
- Multi-device synchronization.
- Production privacy hardening.
- Improved document write recovery.
- Process death recovery.
- Android platform-managed backup policy changes.

## Related Documents

- [Architecture](../architecture.md)
- [Technology Baseline](../technology-baseline.md)
- [Technical Debt Register](../technical-debt.md)
- [ADR-003: Transaction and Balance Model](0003-transaction-and-balance-model.md)
- [ADR-007: Application Settings and Theme Management](0007-application-settings-and-theme-management.md)
