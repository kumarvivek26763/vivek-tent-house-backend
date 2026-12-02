# Vivek Tent House - Auth and Security

Source of truth: `config/SecurityConfig.java`, `auth/**`, `application.properties`, `db/migration/V7__*.sql`.

## Authentication flow

1. Frontend calls `POST /api/v1/auth/login` with email and password.
2. Backend validates credentials with BCrypt and returns a signed JWT.
3. Frontend stores the token and sends it as `Authorization: Bearer <token>` on protected requests.
4. `JwtAuthenticationFilter` validates the token, loads the user, and populates the Spring Security context.
5. `GET /api/v1/auth/me` returns the current user and roles.
6. `POST /api/v1/auth/logout` returns `204`; the API is stateless and does not maintain a server-side token blacklist, so the client must discard the token.

## Auth endpoints

| Method | Path | Access | Notes |
| --- | --- | --- | --- |
| POST | `/api/v1/auth/register` | `ROLE_ADMIN` | Creates a staff account with `ROLE_STAFF`; returns `UserResponse`, not a JWT |
| POST | `/api/v1/auth/login` | Public | Returns JWT |
| GET | `/api/v1/auth/me` | Authenticated | `@PreAuthorize("isAuthenticated()")` |
| POST | `/api/v1/auth/logout` | Authenticated | `@PreAuthorize("isAuthenticated()")`, returns `204` |

### Staff account creation request

`POST /api/v1/auth/register` is retained for backwards compatibility but is no longer public. It requires a valid `ROLE_ADMIN` bearer token and creates a `ROLE_STAFF` account. The backend assigns the role; the request has no role field and any `role`/`roles` JSON properties are ignored. The response is `UserResponse` with status `201`; the new staff user signs in through `POST /auth/login`.

- `name`: required, max 100
- `email`: required, valid email, max 150
- `password`: required, 8-72 chars, at least one letter and one digit

### Login request

- `email`: required, valid email
- `password`: required

### Auth response

`AuthResponse` is returned by `POST /auth/login` and contains `token`, `tokenType`, `expiresIn`, and `user`.

`UserResponse` is returned by `POST /auth/register` (staff creation) and `GET /auth/me`. It contains `id`, `name`, `email`, `enabled`, `roles`, `createdAt`, and `updatedAt`.

## JWT configuration

- `app.jwt.secret` comes from the `JWT_SECRET` environment variable.
- Secret must be Base64 encoded and at least 44 characters (32 decoded bytes).
- `app.jwt.expiration-ms` defaults to `3600000` (1 hour).
- Expected header: `Authorization: Bearer <token>`.
- The server is stateless: no HTTP session, no CSRF, no form login, no HTTP Basic.
- Logout does not revoke the JWT server-side.

Do not commit or expose the JWT secret. It is intentionally omitted from this document.

## Roles and users

Roles are stored in `roles` and seeded by Flyway `V7`:

- `ROLE_ADMIN`
- `ROLE_STAFF`

There is no `ROLE_CUSTOMER`, no anonymous business data access, and no tenant/ownership scoping. Users are stored in `users` with a many-to-many `user_roles` relation.

## Security matcher order (effective)

Spring Security evaluates matchers in declaration order:

1. `OPTIONS /**` - permit all (CORS preflight).
2. `/error` - permit all.
3. `POST /auth/login` - permit all.
4. `POST /enquiries` - permit all.
5. `GET /services`, `GET /services/**` - permit all.
6. `/auth/me`, `/auth/logout` - authenticated.
7. `POST /auth/register` - `ROLE_ADMIN` (staff account creation).
8. `/gallery/admin`, `/gallery/admin/**` - `ROLE_ADMIN`.
9. `POST /gallery` - `ROLE_ADMIN`.
10. `GET /gallery`, `GET /gallery/**` - permit all.
11. `GET` customers/enquiries/bookings/payments/inventory/staff/invoices and subpaths - `ROLE_ADMIN` or `ROLE_STAFF`.
12. `POST /inventory/allocations` - `ROLE_ADMIN` or `ROLE_STAFF`.
13. `PATCH /inventory/allocations/*/return|damage|loss` - `ROLE_ADMIN` or `ROLE_STAFF`.
14. All remaining paths - `ROLE_ADMIN` (expenses, dashboard, all writes/deletes, service writes, gallery admin writes, customer writes, booking writes, payment writes, staff writes, invoice writes).
15. `anyRequest()` - authenticated.

Because of the final broad `ADMIN` matcher, any endpoint not explicitly covered by an earlier public or staff rule is admin-only.

## Capability matrix

| Area | Public | Staff | Admin |
| --- | --- | --- | --- |
| Login | Yes | Yes | Yes |
| Create staff account | No | No | Yes |
| Current user / logout | No | Yes | Yes |
| Services read | Yes | Yes | Yes |
| Services create/update/delete/status | No | No | Yes |
| Public gallery read/search | Yes | Yes | Yes |
| Gallery admin read/write | No | No | Yes |
| Enquiries submit | Yes | Yes | Yes |
| Enquiries list/detail | No | Yes | Yes |
| Enquiries update/status/delete | No | No | Yes |
| Customers list/detail | No | Yes | Yes |
| Customers create/update/delete | No | No | Yes |
| Bookings list/detail | No | Yes | Yes |
| Bookings create/update/status/cancel/complete | No | No | Yes |
| Payments list/detail/summary | No | Yes | Yes |
| Payments create/refund | No | No | Yes |
| Inventory list/detail/search/low-stock | No | Yes | Yes |
| Inventory create/update/delete | No | No | Yes |
| Inventory allocations and returns | No | Yes | Yes |
| Invoices list/detail/pdf/outstanding/summary | No | Yes | Yes |
| Invoices create/update/issue/cancel/payment-status | No | No | Yes |
| Staff list/detail/search/summary | No | Yes | Yes |
| Staff salary field | No | Omitted | Included |
| Staff create/update/status/delete | No | No | Yes |
| Expenses (all endpoints) | No | No | Yes |
| Dashboard analytics | No | No | Yes |

## Error responses

Unauthenticated requests return `401 Unauthorized` from `JwtAuthenticationEntryPoint`.

Authenticated requests without the required role return `403 Forbidden` from `CustomAccessDeniedHandler`.

The JSON shape is:

```json
{
  "timestamp": "2026-11-06T10:15:30",
  "status": 401,
  "error": "Unauthorized",
  "message": "Authentication is required to access this resource",
  "path": "/api/v1/customers"
}
```

Invalid JWTs are handled by the same entry point. Common business exceptions use module handlers with `400`, `404`, or `409` (see `BACKEND_API_CONTRACTS.md`).

## CORS

Allowed origins are configured in `application.properties`:

- `http://localhost:3000`
- `http://localhost:5173`

CORS is applied by Spring Security through the `CorsConfigurationSource` bean. If the frontend runs on another origin, the backend configuration must be updated; a proxy alone will not change the browser origin checks.

## Admin bootstrap

`AdminBootstrap` creates an initial admin when the following properties are configured:

- `app.bootstrap.admin.name`
- `app.bootstrap.admin.email`
- `app.bootstrap.admin.password`

These are blank in the checked-in `application.properties` and must be supplied through environment-specific configuration. Do not commit real values.

## Security findings

### Resolved - Public registration granted staff access

Previous behavior: `AuthService.register` was reachable anonymously and assigned `ROLE_STAFF` to every public registrant. Because staff can read customers, enquiries, bookings, payments, inventory, invoices, and staff records, any anonymous person could self-register and access sensitive business data.

Correction implemented:

1. `SecurityConfig` no longer marks `POST /api/v1/auth/register` as public; the endpoint now requires `ROLE_ADMIN`.
2. `AuthController` enforces `@PreAuthorize("hasRole('ADMIN')")` at the method level as defense in depth.
3. `AuthService.register` was replaced by `AuthService.createStaffAccount`, also protected with `@PreAuthorize("hasRole('ADMIN')")`. It always assigns `ROLE_STAFF` from the database and never accepts a client-supplied role.
4. Public self-registration is disabled. There is no public signup flow and no default staff account.
5. `POST /api/v1/auth/register` now returns `UserResponse` (`201`) rather than a JWT, so admin account creation does not issue a staff token to the caller.

How an administrator creates staff:

1. Sign in with an admin account through `POST /api/v1/auth/login`.
2. Call `POST /api/v1/auth/register` with `Authorization: Bearer <admin token>` and the staff `name`, `email`, and `password`.
3. The new account receives only `ROLE_STAFF` and can then sign in through `POST /auth/login`.

Admin bootstrap is unchanged: `AdminBootstrap` remains the only automatic admin provisioning path, and it still requires explicit environment configuration.

Verified behavior:

- Anonymous `POST /auth/register` returns `401`, for both staff and admin role payloads.
- `ROLE_STAFF` receives `403` when attempting to create staff or admin accounts.
- `ROLE_ADMIN` receives `201` and the created response contains exactly `ROLE_STAFF`.
- Manipulated `role`/`roles` JSON properties are ignored and do not escalate the created account.
- Admin and staff login still return JWTs with the existing claims and roles.
- Public login, services, gallery, and enquiry endpoints remain public; protected business endpoints still require authentication.
- Existing JWT generation/validation, role serialization, and admin bootstrap were not changed.
- No database migration or production data change was required.

Regression tests live in `src/test/java/.../auth/controller/AuthControllerSecurityTest.java`, `.../auth/service/AuthServiceTest.java`, and `.../auth/security/JwtServiceTest.java`.

### High - No customer role or ownership model

There is no customer-facing identity. If the website needs a customer portal (view own enquiries/bookings/invoices), the current role model cannot support it safely. Adding `ROLE_CUSTOMER` requires ownership checks in services or repositories, not just a new role.

### Medium - Public enquiry submission is unauthenticated and unthrottled

`POST /enquiries` is public with no rate limit, CAPTCHA, or duplicate suppression. This is appropriate for a contact form but should be protected against spam and abuse.

### Medium - Logout does not invalidate tokens

JWTs remain valid until expiry (default 1 hour). A stolen token cannot be revoked through logout. For higher security, add short-lived access tokens plus refresh-token rotation and a revocation store.

### Medium - Staff have broad read access

Staff can read all invoices, payments, customers, and staff records. Salary is hidden for staff, but other personal and financial data is not. Confirm this matches the intended least-privilege model.

### Low - Public services endpoint returns inactive services

`GET /services` is public and returns all rows, including `active=false`. The frontend must filter inactive services locally, or the backend should add a public-only active filter.

### Low - Default credentials and secrets hygiene

The checked-in `application.properties` contains placeholders and a datasource password. Move all secrets to environment variables or a secret manager and rotate any credentials that may have been committed.
