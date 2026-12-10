# Contributing

## Local Setup

1. Fork the repo and clone it:
   ```bash
   git clone https://github.com/<your-username>/shopstack-api.git
   cd shopstack-api/e-commers
   ```
2. Create a branch from `main`:
   ```bash
   git checkout -b feat/your-change
   ```
3. Run tests before and after your changes (uses H2 in-memory):
   ```bash
   ./mvnw clean test
   ```

## Guidelines

- Follow the existing feature package structure (`controller`, `service`, `repository`, `dto`, `entity`).
- Wrap API responses in `ApiResponse<T>` and add Bean Validation (`@Valid`) on request DTOs.
- Protect admin routes with `@PreAuthorize("hasRole('ADMIN')")` and check resource ownership in services.
- Keep secrets out of git (use `.env` / environment variables).
- Update docs if you add or change endpoints, and include unit/integration tests for new behavior.
