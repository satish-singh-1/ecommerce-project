# Security Policy

## Supported Versions

| Version | Supported |
|---------|-----------|
| `main` (active) | Yes |

## Security Controls in This Project

- **Stateless JWT Authentication**: Signed with HMAC-SHA256 using an environment-provided `JWT_SECRET`.
- **Refresh Token Rotation**: Old refresh tokens are invalidated on `/api/auth/refresh` and cleared on `/api/auth/logout`.
- **Password Storage**: Passwords are hashed using BCrypt (`BCryptPasswordEncoder`).
- **Role & Ownership Enforcement**: Admin endpoints require `ROLE_ADMIN` via `@PreAuthorize`, and user resources (cart, orders, payments, reviews, notifications) verify ownership against the authenticated JWT principal.
- **Environment Configuration**: Database credentials and JWT secrets are externalized via environment variables (`.env` is gitignored).

## Reporting a Vulnerability

If you discover a security vulnerability, please **do not** open a public GitHub issue. Instead, report it privately via GitHub Security Advisories or contact the maintainer (`@satish-singh-1`) directly with reproduction details. We will acknowledge receipt and work on a fix promptly.
