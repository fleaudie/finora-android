
# Contributing to Finora

Thank you for contributing to Finora.

This document defines the development workflow, coding
standards, and contribution requirements for the project.

## 1. Development Principles

- Keep the main branch stable and buildable.
- Follow the established project architecture.
- Prefer simple, maintainable, and testable solutions.
- Protect user privacy and financial data.
- Avoid unnecessary dependencies and complexity.
- Do not introduce paid service dependencies.
- Document significant technical decisions.
- Use English for code, commits, issues, and technical documentation.

## 2. Development Environment

The project uses:

- Android Studio
- Kotlin
- Jetpack Compose
- Material 3
- Gradle Kotlin DSL
- Gradle Version Catalog
- Git and GitHub

Use the Gradle Wrapper included in the repository.
Do not commit machine-specific configuration files.

## 3. Git Workflow

Finora follows GitHub Flow.

1. Select an approved task.
2. Synchronize the main branch.
3. Create a dedicated task branch.
4. Implement the required changes.
5. Write or update relevant tests.
6. Run local validation checks.
7. Push the task branch.
8. Open a pull request.
9. Review and validate the changes.
10. Squash and merge into main.
11. Delete the completed task branch.

Direct commits to main are not permitted during
normal development.

## 4. Branch Naming Convention

Use the following format:

    <type>/<task-id>-<short-description>

Supported branch types:

| Type | Purpose |
| --- | --- |
| feature | New functionality |
| fix | Bug fixes |
| refactor | Code restructuring |
| chore | Project maintenance |
| docs | Documentation |
| test | Test-related changes |
| hotfix | Urgent fixes |

Examples:

- feature/FIN-020-add-transaction
- fix/FIN-025-balance-calculation
- refactor/FIN-032-transaction-repository
- chore/FIN-003-version-catalog
- docs/FIN-008-project-documentation

## 5. Commit Message Convention

Finora follows Conventional Commits.

Format:

    <type>(<scope>): <description>

Supported commit types:

- feat: New functionality
- fix: Bug fix
- refactor: Code restructuring
- docs: Documentation changes
- test: Test additions or updates
- build: Build system or dependency changes
- ci: Continuous integration changes
- perf: Performance improvements
- style: Formatting-only changes
- chore: Maintenance tasks
- revert: Revert a previous change

Examples:

    feat(transactions): add transaction creation
    fix(accounts): correct balance calculation
    build(deps): configure version catalog
    docs(project): update contribution guidelines
    test(budgets): cover monthly budget calculations

Commit messages should:

- Use English.
- Use the imperative mood.
- Describe a single logical change.
- Remain concise and meaningful.
- Avoid unnecessary punctuation.
- Reference the relevant task when appropriate.

## 6. Pull Request Requirements

Every pull request must:

- Have a clear Conventional Commit-style title.
- Reference the relevant task or issue.
- Explain the purpose of the changes.
- Include testing and validation results.
- Include screenshots for relevant UI changes.
- Identify known limitations or risks.
- Avoid unrelated changes.
- Satisfy the task acceptance criteria.

Pull requests must be reviewed before merging.

During solo development, a documented self-review
is required when an independent reviewer is unavailable.

## 7. Merge Strategy

Squash merging is the standard merge strategy.

- Keep the main branch history linear.
- Do not force-push to main.
- Do not delete the main branch.
- Delete completed task branches after merging.
- Resolve relevant review findings before merging.
- Synchronize the local main branch after merging.

## 8. Code Quality

- Follow Kotlin coding conventions.
- Use meaningful names.
- Avoid unnecessary code duplication.
- Keep functions and classes focused.
- Prefer immutable state where appropriate.
- Avoid hardcoded user-facing strings.
- Do not leave unused imports or dead code.
- Document non-obvious business rules.
- Follow the established architecture boundaries.
- Follow the repository's EditorConfig configuration.
- Use Detekt for static code analysis.
- Use ktlint for Kotlin code style validation.
- Resolve relevant Android Lint findings.
- Do not suppress quality findings without a documented justification.
- Track deferred technical improvements in the technical debt register.

## 9. Testing and Validation

Relevant changes must include appropriate tests.

### Local Validation

Before opening a pull request, run the applicable checks from the project root.

On Linux and macOS:

```bash
./gradlew assembleDebug
./gradlew test
./gradlew lint
./gradlew detekt
./gradlew ktlintCheck
```

On Windows:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat test
.\gradlew.bat lint
.\gradlew.bat detekt
.\gradlew.bat ktlintCheck
```

### Testing Principles

- Write unit tests for business rules and financial calculations.
- Keep tests deterministic and independent.
- Use synthetic data for development and testing.
- Add regression tests for relevant bug fixes.
- Use instrumented and UI tests where appropriate.

### Continuous Integration

The Android CI workflow automatically runs build, unit test, lint, Detekt, and ktlint checks.

CI is triggered by:

- Pull requests targeting main.
- Pushes to main.
- Manual workflow dispatches.

All configured CI checks must pass before merging a pull request.

Documentation-only changes may mark local build and test checks as not applicable with a clear explanation. Automated CI checks remain mandatory.

See [.github/workflows/ci.yml](.github/workflows/ci.yml) for the current CI configuration.

## 10. Security and Privacy

Never commit:

- Passwords or access tokens
- API keys or private credentials
- Signing keys or keystores
- Local environment configuration
- Personal financial records
- User databases or backups
- Sensitive information in logs

Use synthetic data for development and testing.

## 11. Definition of Done

A task is considered complete when:

- Acceptance criteria are satisfied.
- Implementation follows project standards.
- Relevant tests are added or updated.
- Applicable build and quality checks pass.
- Review findings are resolved.
- Documentation is updated where necessary.
- The pull request is merged.
- The associated task status is updated.
- No unresolved critical defects remain.

## 12. Repository Protection

Repository protection rules should be enabled
where supported by the current GitHub plan.

When technical enforcement is unavailable,
the documented workflow remains mandatory.

No paid GitHub plan is required for development.

## 13. License

Contributions to this project are provided under
the MIT License.

See the LICENSE file for details.
