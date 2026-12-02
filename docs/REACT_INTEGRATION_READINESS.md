    # Vivek Tent House - React Integration Readiness

Assessment based only on the backend source in this repository. The React app at `C:\Users\vivek\Desktop\tent house` was not modified or inspected.

## Verdict

The backend is usable for an admin dashboard and a public marketing site, but it is **not ready for a customer self-service portal** without backend changes.

- Ready: public services, public gallery, enquiry submission, admin login, admin-only staff account creation, CRUD for customers/services/enquiries/bookings/payments/expenses/inventory/invoices/staff, dashboard analytics.
- Not ready: public self-registration, customer accounts, customer-owned data access, online booking by customers, availability checks, server-side pagination for most lists, upload endpoints, token revocation.

## Connection settings

| Setting | Value |
| --- | --- |
| Backend base URL | `http://localhost:8080` |
| API prefix | `/api/v1` |
| Local frontend origins allowed by CORS | `http://localhost:3000`, `http://localhost:5173` |
| Auth header | `Authorization: Bearer <token>` |
| Default token lifetime | 1 hour |

Use an environment variable such as `VITE_API_BASE_URL=http://localhost:8080`. If the frontend is served from any other origin, update the backend CORS configuration.

## Authentication integration

### Login

```http
POST /api/v1/auth/login
Content-Type: application/json

{ "email": "admin@example.com", "password": "secret" }
```

Response:

```json
{
  "token": "<jwt>",
  "tokenType": "Bearer",
  "expiresIn": 3600000,
  "user": {
    "id": 1,
    "name": "Admin",
    "email": "admin@example.com",
    "enabled": true,
    "roles": ["ROLE_ADMIN"],
    "createdAt": "2026-11-06T10:00:00",
    "updatedAt": "2026-11-06T10:00:00"
  }
}
```

### Client storage

- Store the JWT in memory or a secure cookie strategy. `localStorage` works but is exposed to XSS.
- Attach the token to every protected request.
- On `401`, clear the token and redirect to login.
- On `403`, show an authorization message; do not retry.
- Call `POST /auth/logout` for symmetry, but the token remains valid until expiry. The client must delete it.
- `GET /auth/me` is the source of truth for role-based UI gating.

### Role-based UI

Use `user.roles` to gate navigation:

- `ROLE_ADMIN`: full dashboard, expenses, dashboard analytics, all writes, gallery admin, staff salary.
- `ROLE_STAFF`: read-only business data plus inventory allocations/returns and invoice PDF/download.

Do not rely on UI gating for security. The backend is authoritative.

### Creating staff accounts (admin only)

Public registration is disabled. Do not build a public "sign up" page. An authenticated admin creates staff accounts with:

```http
POST /api/v1/auth/register
Authorization: Bearer <admin token>
Content-Type: application/json

{ "name": "New Staff", "email": "staff@example.com", "password": "Password1" }
```

Response: `201 Created` with `UserResponse` (`roles: ["ROLE_STAFF"]`); no JWT is returned for the new account. The staff member signs in separately through `POST /auth/login`. Anonymous requests return `401`; staff requests return `403`. The backend ignores any client-supplied `role`/`roles` properties. The admin UI should show this action only to `ROLE_ADMIN` users and should not send a role field.

## Public site integration

| Feature | Endpoint | Notes |
| --- | --- | --- |
| Services list | `GET /api/v1/services` | Returns inactive services too; filter `active === true` in the UI |
| Service detail | `GET /api/v1/services/{id}` | Public |
| Gallery list | `GET /api/v1/gallery?page=0&size=20` | Published images only; bare array |
| Gallery by category | `GET /api/v1/gallery/category/{category}` | Published only |
| Featured gallery | `GET /api/v1/gallery/featured` | Published and featured only |
| Gallery search | `GET /api/v1/gallery/search?title=` | Published only |
| Submit enquiry | `POST /api/v1/enquiries` | Public; no rate limit |

### Public enquiry payload

```json
{
  "customerName": "Ravi Kumar",
  "customerPhone": "9876543210",
  "customerEmail": "ravi@example.com",
  "eventType": "Wedding",
  "eventDate": "2027-02-14",
  "eventLocation": "Vivek Tent House Lawn",
  "message": "Approx 300 guests",
  "serviceIds": [1, 4]
}
```

`customerId` is optional. When omitted, the enquiry stores the contact fields directly and does **not** create a customer record. When supplied, the ID must already exist or the request returns `404`.

## Admin integration by module

| Module | Main list endpoint | Response shape | Create/update |
| --- | --- | --- | --- |
| Customers | `GET /customers` | array | `POST`, `PUT /{id}` |
| Enquiries | `GET /enquiries` | array | `POST`, `PUT /{id}`, `PATCH /{id}/status` |
| Bookings | `GET /bookings` | array | `POST`, `PUT /{id}`, `PATCH /{id}/status`, `/cancel`, `/complete` |
| Payments | `GET /payments` | array | `POST`, `PATCH /{id}/status` |
| Expenses | `GET /expenses` | array | `POST`, `PUT /{id}`, `PATCH /{id}/status` |
| Inventory | `GET /inventory` | array | `POST`, `PUT /{id}`, allocation endpoints |
| Invoices | `GET /invoices` | Spring `Page` | `POST`, `PUT /{id}`, `PATCH /{id}/issue`, `/cancel` |
| Staff | `GET /staff` | array | `POST`, `PUT /{id}`, `PATCH /{id}/status` |
| Gallery admin | `GET /gallery/admin` | array | `POST`, `PUT /gallery/admin/{id}`, publish/feature/order |
| Dashboard | `GET /dashboard/overview` plus 20 analytics endpoints | objects/arrays | read-only |

### Response shape differences

- Invoices return `Page<T>`: read `response.data.content`.
- Gallery admin and public gallery return bare arrays.
- All other list endpoints return bare arrays.
- Do not assume a shared `{ data, meta }` envelope anywhere.

## Date and time handling

- `LocalDate` fields (`eventDate`, `invoiceDate`, `dueDate`, `expenseDate`, `joiningDate`) are `yyyy-MM-dd` strings.
- `LocalDateTime` fields (`createdAt`, `updatedAt`, `paymentDate`, `allocatedAt`, `returnedAt`, `occurredAt`) have **no timezone offset**.
- Browsers interpret `2026-11-06T10:15:30` as local time. If the backend and browser are in different timezones, display will drift.
- For display-only timestamps, parse with a local-date-time parser rather than relying on `new Date(string)`.
- For "today" calculations used by dashboard filters, send explicit ISO dates rather than relying on server time.

Recommended helpers:

- Use `date-fns` `format` / `parseISO` for `LocalDate`.
- Keep all filter dates as `yyyy-MM-dd` strings in state.
- Do not append `Z` unless the backend starts emitting UTC instants.

## Money handling

- All money values are `BigDecimal` with 2 decimal places and are serialized as JSON numbers.
- JavaScript numbers are safe for the expected magnitudes, but totals should be formatted, not recomputed with floating point where precision matters.
- Display with `Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' })`.
- Treat missing or null optional amounts defensively in the UI.

## Error handling

All module handlers return a consistent error object:

```json
{
  "timestamp": "2026-11-06T10:15:30",
  "status": 400,
  "error": "Bad Request",
  "message": "validation failed",
  "path": "/api/v1/bookings",
  "fieldErrors": {
    "customerId": "must not be null"
  }
}
```

Recommended axios/fetch interceptor behavior:

- `400`: show `fieldErrors` next to form fields when present; otherwise show `message`.
- `401`: clear token and redirect to login.
- `403`: show "You do not have permission".
- `404`: show "Not found" and return to the list.
- `409`: show `message` as a business conflict (duplicate, invalid transition, insufficient stock, etc.).
- `500`: show a generic error and log the request.

## Known integration gaps

### 1. No customer identity or portal

There is no `ROLE_CUSTOMER`. Public users cannot view their own enquiries, bookings, payments, or invoices. Any customer portal requires backend work: new role, ownership fields, and authorization checks.

### 2. No public booking creation

`POST /bookings` is admin-only. The public site can only submit an enquiry. If the product needs self-service booking, add a customer-facing endpoint with ownership and availability checks.

### 3. No availability or conflict detection

Booking creation does not check whether services or inventory are already committed on the event date. Double-booking is possible. Add availability logic before promising real-time booking.

### 4. Limited pagination and filtering

Most list endpoints return all rows. This will degrade as data grows.

- Paginated by the backend: invoice lists, gallery `page`/`size`.
- Not paginated: customers, enquiries, bookings, payments, expenses, inventory, staff, invoice outstanding.
- No search/filter for customers, bookings, or payments.
- Recommended: add server-side pagination and filters before building large tables.

### 5. Gallery uploads are URL-based only

There is no file upload endpoint. Admin must paste a Google Drive file URL. Only `drive.google.com` file URLs are accepted. The UI should validate the same pattern before submitting.

### 6. No PDF inline preview

Invoice PDF is returned as an attachment. The frontend can open it in a new tab or download it; inline rendering depends on the browser.

### 7. Token revocation is absent

Logout does not invalidate the token. For an admin app, keep the token lifetime short and consider refresh-token rotation.

### 8. Hardcoded local CORS origins

Production frontend origins must be added to the backend configuration, or the app must be served through the same origin.

### 9. No rate limiting

Public enquiry and auth endpoints are unthrottled. Add CAPTCHA or backend rate limiting to prevent spam and brute-force login attempts.

### 10. Public staff registration is disabled

`POST /auth/register` is admin-only and creates a `ROLE_STAFF` account from an admin session. Anonymous self-registration returns `401`; staff attempts return `403`. There is no public sign-up page and no self-service account creation. Public visitors should use the enquiry form instead. See `BACKEND_AUTH_SECURITY.md` for the remediation details.

## Suggested frontend structure

```text
src/
  api/
    client.ts          # base URL, JWT interceptor, error normalization
    auth.ts
    customers.ts
    services.ts
    enquiries.ts
    bookings.ts
    payments.ts
    expenses.ts
    inventory.ts
    invoices.ts
    staff.ts
    gallery.ts
    dashboard.ts
  stores/
    auth.ts            # token + current user + role helpers
  types/
    api.ts             # DTO types mirroring BACKEND_API_CONTRACTS.md
  pages/
    public/            # home, services, gallery, enquiry form
    admin/             # dashboard, customers, bookings, payments, ...
```

## Recommended backend changes before production

1. Completed: public registration was restricted to authenticated admins; anonymous users can no longer create `ROLE_STAFF` or `ROLE_ADMIN` accounts.
2. Add `ROLE_CUSTOMER` plus ownership checks if a customer portal is required.
3. Add server-side pagination, search, and filters to high-volume lists.
4. Add booking availability/conflict detection.
5. Add rate limiting and CAPTCHA to public auth/enquiry endpoints.
6. Add token revocation or short-lived access tokens with refresh rotation.
7. Move secrets out of `application.properties` and rotate exposed values.
8. Add timezone strategy (store UTC instants or document the fixed local timezone).
9. Add automated tests for status transitions, payment limits, and inventory adjustments.
10. Add file upload/storage if admins should not paste Google Drive URLs.
