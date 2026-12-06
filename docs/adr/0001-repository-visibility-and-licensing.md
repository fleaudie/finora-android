# ADR-001: Repository Visibility and Licensing

## Status

Accepted

## Context

Finora is an Android portfolio project developed using professional software engineering practices.

The project requires controlled repository visibility, clear licensing, and zero-cost development infrastructure.

## Decision

- Maintain the repository as a private GitHub repository during development.
- Use GitHub Free.
- License the project under the MIT License.
- Keep the LICENSE file in the repository root.
- Evaluate public repository visibility when the project is ready for portfolio publication.
- Do not require paid GitHub subscriptions.

## Rationale

A private repository provides controlled access during active development.

The MIT License establishes clear licensing terms for the project.

Repository visibility and software licensing are independent decisions.

## Consequences

### Positive

- Controlled repository access during development.
- Clear licensing terms.
- No mandatory subscription costs.
- Flexibility for future portfolio publication.

### Trade-offs

- Some repository governance features may be unavailable for private repositories under GitHub Free.
- Public portfolio visibility requires a future repository visibility decision.

## Related Documents

- [Project License](../../LICENSE)
- [Contribution Guidelines](../../CONTRIBUTING.md)
- [ADR-002](0002-branch-protection-and-governance.md)
