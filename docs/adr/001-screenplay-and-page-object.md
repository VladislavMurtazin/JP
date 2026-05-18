# ADR-001: Hybrid Screenplay + Page Object Model

## Status

Accepted

## Context

PayFlow Recurring Payments UI has complex forms, validations, and calendar interactions. The team needs:

- Stable locator maintenance when frontend changes
- Readable business scenarios for product/QA review
- Parallel-safe tests without shared browser state

## Decision

Use a **hybrid**:

| Layer | Responsibility |
|-------|----------------|
| `locators/*` | Selectors only (`data-testid` first) |
| `pages/*` (interface + impl) | Atomic UI actions, explicit waits |
| `steps/*` (Actor, Tasks) | Business flows ("create monthly subscription") |
| `tests/*` | Orchestration + assertions only |

API tests use **Kotlin DSL** separate from Java Page Objects.

## Consequences

**Positive**

- Locator changes isolated to one package
- Screenplay tasks reusable in E2E (UI + API)
- Tests read like Gherkin without Cucumber overhead

**Negative**

- More packages than pure POM
- Kotlin + Java dual compilation in Maven

## Alternatives considered

- Pure Screenplay — rejected: steeper onboarding for Java team
- Pure POM — rejected: tests become long and business-opaque
- Cucumber BDD — rejected: duplicate maintenance (features + steps + PO)
