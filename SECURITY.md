# Security Policy

## Supported Versions

| Version | Supported |
|---------|-----------|
| `main`  | Yes       |

## Security Practices

- Stateless HMAC-SHA256 JWT auth with `JWT_SECRET` read from environment variables
- Refresh token rotation on `/api/auth/refresh` and invalidation on `/api/auth/logout`
- BCrypt password hashing
- Role checks (`ROLE_ADMIN`) and user ownership checks across orders, payments, cart, reviews, and notifications

## Reporting Issues

If you find a security bug, please don't open a public issue. Contact `satishkumarsingh2092003@gmail.com` or use GitHub Security Advisories with details to reproduce it.
