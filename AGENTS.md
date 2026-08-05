# AGENTS.md

## Project context
- This repository contains a Java 21 Spring Boot 3 REST API and a Next.js/TypeScript frontend for a developer community platform.
- The Maven project lives in `developer-community-platform/`; local development is orchestrated with Docker Compose and PostgreSQL.
- Main concerns include Spring Web controllers, Spring Security/JWT authentication, Spring Data JPA persistence, Flyway migrations, PostgreSQL configuration, validation, and OpenAPI/Swagger documentation.
- The backend follows Clean Architecture with `domain`, `application`, `adapters/in`, `adapters/out`, and `infrastructure` layers.

## Operating model
- Treat Notion's **Codex Operating System** as the source of truth when a Notion connector/tool is available.
- Before changing code, inspect the repository to confirm the actual stack, architecture, package manager, commands, and project profile.
- Do not generate `.agents/skills/...` files unless the user explicitly requests local skill files.
- Prefer conservative, repo-evidenced decisions over assumptions when an exact Notion project profile is unavailable.

## Agent roles
- `technical-orchestrator`: coordinates work, classifies task type, chooses only the agents needed, and consolidates results.
- `appsec-reviewer`: always accompanies the orchestrator; reviews secrets, auth, permissions, sensitive configuration, dependency/security risks, and indirect impacts.
- `fullstack-dev-advisor`: use for implementation, refactor, debugging, backend/frontend architecture, API design, clean code, SOLID, strong typing where applicable, DEV readiness, and maintainability.
- `qa-api-reviewer`: use for behavior changes, API contracts, validation changes, bug fixes, regression risk, tests, and DEV smoke testing.

## Assignment rules
- Simple tasks: use `technical-orchestrator` plus `appsec-reviewer`.
- Development tasks: add `fullstack-dev-advisor`.
- Security-sensitive tasks: deepen review with `appsec-reviewer`.
- QA/regression tasks: add `qa-api-reviewer`.
- DEV/AWS/CI-CD tasks: use `fullstack-dev-advisor` plus `appsec-reviewer`; add `qa-api-reviewer` when smoke testing applies.
- Critical, ambiguous, or cross-cutting tasks may use all agents, but do not invoke all agents by default.

## Coding guidelines
- Keep changes scoped and consistent with Java/Spring Boot conventions already used by the project.
- Respect dependency direction: domain models remain independent of web concerns; application services coordinate use cases; adapters translate HTTP/persistence concerns; infrastructure contains framework wiring.
- Use Repository, Service, DTO, and Strategy patterns where they clarify responsibilities. Keep strategies focused on replaceable business policies.
- Prefer constructor injection for new Spring components; avoid expanding field injection in new code.
- Keep controllers thin and place business logic in services.
- Document each non-trivial class and method with a concise comment or Javadoc that explains its functional intent, business rule, security constraint, or integration responsibility. Do not add comments that merely repeat the method name.
- Validate request DTOs with Jakarta Bean Validation and return appropriate HTTP status codes.
- Avoid leaking stack traces, secrets, tokens, passwords, or private environment values in logs or API responses.
- Do not hardcode production secrets. Use environment variables or externalized configuration for sensitive values.
- Keep Flyway migrations deterministic and avoid destructive schema changes without explicit approval.
- Do not commit build artifacts or generated `target/` content unless explicitly required.

## Validation commands
- From `developer-community-platform/`, run `mvn test` when Java 21 and Maven are installed, or run the equivalent Maven command in the configured Docker image.
- From the repository root, run `docker compose config` to validate service configuration and `docker compose up --build` for DEV smoke testing when Docker services are available.
