# ADR-002: Branch Protection and Manual Governance

## Status

Accepted

## Context

Finora uses a private GitHub repository under the GitHub Free plan.

Technical enforcement of branch protection rules is limited by the current repository visibility and subscription plan.

The project must maintain professional engineering governance without requiring paid infrastructure.

## Decision

- Use main as the default branch.
- Follow GitHub Flow.
- Use dedicated task branches.
- Prohibit direct commits to main during normal development.
- Require pull requests for task integration.
- Require documented self-review when an independent reviewer is unavailable.
- Require successful configured CI checks before merging.
- Use squash merging as the standard merge strategy.
- Keep automatic merging disabled.
- Delete completed head branches after merging.
- Apply branch protection requirements through documented manual governance when technical enforcement is unavailable.

## Rationale

Manual governance allows the project to preserve engineering discipline without introducing subscription costs.

Automated CI provides technical validation, while documented review procedures provide process-level control.

## Consequences

### Positive

- Zero-cost repository governance.
- Consistent development workflow.
- Linear main branch history.
- Traceable changes through issues and pull requests.
- Automated quality verification.

### Trade-offs

- Manual compliance is required.
- Branch protection requirements are not fully enforced by GitHub.
- Successful CI checks must be verified before merging.

## Known Limitation

This limitation is tracked as SG-001 in the technical debt register.

## Review Conditions

Reevaluate this decision if repository visibility, collaboration requirements, or GitHub Free capabilities change.

## Related Documents

- [ADR-001](0001-repository-visibility-and-licensing.md)
- [Contribution Guidelines](../../CONTRIBUTING.md)
- [Technical Debt Register](../technical-debt.md)
- [Android CI Workflow](../../.github/workflows/ci.yml)
