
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

Finora uses an incremental solo development workflow.

1. Synchronize the local main branch.
2. Implement a logical feature or improvement.
3. Write or update relevant tests.
4. Run applicable local validation checks.
5. Review the changes and documentation.
6. Create a Conventional Commit.
7. Push the changes to GitHub.
8. Verify GitHub Actions results.

Direct commits to main are permitted during solo
development.

Feature branches and pull requests may be used when
additional isolation or review is beneficial.

## 4. Branch Naming Convention

When a separate branch is needed, use:

    <type>/<short-description>

Examples:

- feature/budget-management
- fix/balance-calculation
- refactor/transaction-repository
- docs/update-architecture

Task identifiers are not required.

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

Pull requests are optional during solo development.

When used, a pull request should include:

- A clear description of the changes.
- Relevant testing and validation results.
- Screenshots for significant UI changes.
- Known limitations or risks.

Review and resolve relevant findings before merging.

## 7. Integration Strategy

- Keep main stable and buildable.
- Use logical Conventional Commits.
- Do not force-push to main.
- Do not delete the main branch.
- Prefer squash merging when using feature branches.
- Remove completed temporary branches.
- Verify CI results after integration.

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

Before committing and pushing implementation changes, run the applicable checks from the project root.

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

All configured CI checks must pass after integration.

CI failures must be investigated and resolved before
continuing feature development.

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

A feature or improvement is considered complete when:

- Intended functionality is implemented.
- Implementation follows project standards.
- Relevant tests are added or updated.
- Applicable local quality checks pass.
- Review findings are resolved.
- Documentation is updated where necessary.
- Known limitations are recorded.
- Changes are committed and pushed.
- GitHub Actions checks pass.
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
