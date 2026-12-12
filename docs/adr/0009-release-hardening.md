# ADR-009: Release hardening

## Status

Accepted for v1.0.0 portfolio release.

## Decision

Validate currency at Money construction and final account balances atomically on account and transaction writes and before backup restore. Use nullable monetary results for budget overflow. Preserve Room schema 4.

Encrypt new backup documents using platform JCA AES-256-GCM and PBKDF2-HMAC-SHA256 (600,000 iterations), random 16-byte salt and 12-byte nonce, 128-bit tag. Preserve the inner JSON format and accept legacy plaintext imports with an empty password. Disable Android platform backup and configure explicit exclusions. Enable R8 and resource shrinking with optional local signing configuration.

## Consequences

Portable backups require the original password; no recovery service exists. Authentication establishes integrity under the password-derived key, not sender identity. Legacy plaintext and CSV files remain unprotected. The local database is not encrypted by this feature. Base64 reduces effective payload capacity under the 20 MiB document limit. Full streaming, OEM coverage, lifecycle recovery and adversarial input review remain deferred. See the technical debt register.
