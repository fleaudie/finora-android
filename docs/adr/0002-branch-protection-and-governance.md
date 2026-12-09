# ADR-002: Repository Governance

## Status

Accepted (Revised)

## Context

Finora is developed as a solo Android engineering
portfolio project.

Repository governance must preserve engineering quality
without unnecessary administrative overhead or paid
infrastructure.

The initial task-based GitHub Flow workflow has been
replaced with incremental solo development.

## Decision

- Use main as the default development branch.
- Allow direct commits to main during solo development.
- Organize development around logical product features.
- Use Conventional Commits.
- Review changes before committing.
- Run applicable local quality checks before pushing.
- Verify GitHub Actions results after pushing.
- Resolve CI failures before continuing development.
- Keep main stable and buildable.
- Use feature branches and pull requests when appropriate.
- Do not require task identifiers, sprint administration
  or GitHub Project Boards.
- Do not force-push to main.
- Preserve zero-cost development infrastructure.

## Rationale

The revised workflow reduces administrative overhead
while preserving automated validation, traceable commits,
technical documentation and engineering discipline.

## Consequences

### Positive

- Faster incremental development.
- Reduced administrative overhead.
- Traceable Git history.
- Continued automated quality verification.
- Zero-cost repository governance.

### Trade-offs

- Local validation and self-review depend on manual
  compliance.
- Remote CI validation occurs after direct pushes.
- Independent review is not guaranteed during solo
  development.

## Known Limitation

Branch protection enforcement remains dependent on
repository visibility and GitHub plan capabilities.

This limitation is tracked as SG-001.

## Review Conditions

Reevaluate this decision when introducing collaborators,
production release workflows or additional repository
governance requirements.

## Related Documents

- [ADR-001](0001-repository-visibility-and-licensing.md)
- [Contribution Guidelines](../../CONTRIBUTING.md)
- [Technical Debt Register](../technical-debt.md)
- [Android CI Workflow](../../.github/workflows/ci.yml)
