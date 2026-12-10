# Contributing to E-Commerce REST API

Thank you for your interest in contributing! Please follow these guidelines to keep the codebase clean, secure, and consistent.

## Getting Started

1. Fork the repository and clone your fork:
   ```bash
   git clone https://github.com/<your-username>/ecommerce-project.git
   cd ecommerce-project/e-commers
   ```
2. Create a feature or fix branch from `main`:
   ```bash
   git checkout -b feat/your-feature-name
   ```
3. Run the test suite (uses H2 in-memory DB, no local MySQL required):
   ```bash
   ./mvnw clean test
   ```

## Coding Standards

- **Java 21 & Spring Boot 3.5.x** conventions; follow the feature-based package structure (`controller`, `service`, `repository`, `dto`, `entity`).
- Wrap controller responses in `ApiResponse<T>`.
- Add Bean Validation (`@Valid`, `@NotBlank`, `@NotNull`, etc.) on all request DTOs.
- Protect admin endpoints with `@PreAuthorize("hasRole('ADMIN')")` and verify resource ownership in services.
- Never hardcode secrets or commit `.env` files.
- Add unit tests (Mockito) and/or MockMvc integration tests for new features or bug fixes.

## Commit Message Convention

We follow [Conventional Commits](https://www.conventionalcommits.org/):

- `feat(<scope>): add new capability`
- `fix(<scope>): resolve a bug`
- `refactor(<scope>): code restructuring without behavior change`
- `test(<scope>): add or update tests`
- `docs: update documentation`
- `chore: build, CI, or dependency updates`

## Pull Request Process

1. Ensure `./mvnw clean test` passes with zero failures.
2. Update `README.md` or `e-commers/implementation.md` when adding or changing API endpoints.
3. Open a Pull Request targeting `main` and complete the PR checklist.
