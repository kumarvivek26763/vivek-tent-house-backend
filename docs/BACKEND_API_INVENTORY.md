# Vivek Tent House - Backend API Inventory

Read-only inventory generated from the Spring Boot source in this repository.

## Overview

| Item | Value |
| --- | --- |
| Base URL (local) | `http://localhost:8080` |
| API prefix | `/api/v1` |
| Controllers | 12 |
| Unique endpoint combinations | **127** |
| Content type | `application/json` (exception: invoice PDF) |
| Authentication | `Authorization: Bearer <JWT>` |
| Public API surface | Auth login, public services, public gallery, enquiry submission |

### Endpoint counts by module

| Module | Endpoints |
| --- | ---: |
| Auth | 4 |
| Customers | 5 |
| Services | 6 |
| Enquiries | 6 |
| Bookings | 9 |
| Payments | 6 |
| Expenses | 15 |
| Gallery | 14 |
| Inventory | 15 |
| Invoices | 16 |
| Staff | 10 |
| Dashboard | 21 |
| **Total** | **127** |

### Access labels used below

- `PUBLIC` - no token required.
- `AUTH` - any authenticated user.
- `STAFF+` - `ROLE_ADMIN` or `ROLE_STAFF`.
- `ADMIN` - `ROLE_ADMIN` only.

### Success status conventions

- `GET` - `200 OK`
- `POST` create - `201 Created`
- `PUT` / `PATCH` - `200 OK`
- `DELETE` - `204 No Content`
- Validation or business failures use the module exception handlers (see `BACKEND_API_CONTRACTS.md`).

## Auth - 4 endpoints

Base path: `/api/v1/auth`

| Method | Path | Access | Request | Response | Success |
| --- | --- | --- | --- | --- | --- |
| POST | `/register` | ADMIN | `RegisterRequest` | `UserResponse` | 201 |
| POST | `/login` | PUBLIC | `LoginRequest` | `AuthResponse` | 200 |
| GET | `/me` | AUTH | - | `UserResponse` | 200 |
| POST | `/logout` | AUTH | - | none | 204 |

Note: `POST /register` is admin-only staff account creation. It always assigns `ROLE_STAFF`, ignores client role fields, and returns `UserResponse` without a JWT. See `BACKEND_AUTH_SECURITY.md`.

## Customers - 5 endpoints

Base path: `/api/v1/customers`

| Method | Path | Access | Request | Response | Success |
| --- | --- | --- | --- | --- | --- |
| POST | `` | ADMIN | `CustomerRequest` | `CustomerResponse` | 201 |
| GET | `` | STAFF+ | - | `List<CustomerResponse>` | 200 |
| GET | `/{id}` | STAFF+ | - | `CustomerResponse` | 200 |
| PUT | `/{id}` | ADMIN | `CustomerRequest` | `CustomerResponse` | 200 |
| DELETE | `/{id}` | ADMIN | - | none | 204 |

No pagination, search, or filter parameters.

## Services - 6 endpoints

Base path: `/api/v1/services`

| Method | Path | Access | Request | Response | Success |
| --- | --- | --- | --- | --- | --- |
| POST | `` | ADMIN | `ServiceRequest` | `ServiceResponse` | 201 |
| GET | `` | PUBLIC | - | `List<ServiceResponse>` | 200 |
| GET | `/{id}` | PUBLIC | - | `ServiceResponse` | 200 |
| PUT | `/{id}` | ADMIN | `ServiceRequest` | `ServiceResponse` | 200 |
| DELETE | `/{id}` | ADMIN | - | none | 204 |
| PATCH | `/{id}/status` | ADMIN | `ServiceStatusRequest` | `ServiceResponse` | 200 |

`GET /services` returns all services, including inactive ones. No pagination or filter parameters.

## Enquiries - 6 endpoints

Base path: `/api/v1/enquiries`

| Method | Path | Access | Request | Response | Success |
| --- | --- | --- | --- | --- | --- |
| POST | `` | PUBLIC | `EnquiryRequest` | `EnquiryResponse` | 201 |
| GET | `` | STAFF+ | - | `List<EnquiryResponse>` | 200 |
| GET | `/{id}` | STAFF+ | - | `EnquiryResponse` | 200 |
| PUT | `/{id}` | ADMIN | `EnquiryRequest` | `EnquiryResponse` | 200 |
| PATCH | `/{id}/status` | ADMIN | `EnquiryStatusRequest` | `EnquiryResponse` | 200 |
| DELETE | `/{id}` | ADMIN | - | none | 204 |

No pagination, search, or filter parameters.

## Bookings - 9 endpoints

Base path: `/api/v1/bookings`

| Method | Path | Access | Request | Response | Success |
| --- | --- | --- | --- | --- | --- |
| POST | `` | ADMIN | `BookingRequest` | `BookingResponse` | 201 |
| POST | `/from-enquiry/{enquiryId}` | ADMIN | `BookingFromEnquiryRequest` (optional body) | `BookingResponse` | 201 |
| GET | `` | STAFF+ | - | `List<BookingResponse>` | 200 |
| GET | `/{id}` | STAFF+ | - | `BookingResponse` | 200 |
| GET | `/number/{bookingNumber}` | STAFF+ | - | `BookingResponse` | 200 |
| PUT | `/{id}` | ADMIN | `BookingRequest` | `BookingResponse` | 200 |
| PATCH | `/{id}/status` | ADMIN | `BookingStatusRequest` | `BookingResponse` | 200 |
| PATCH | `/{id}/cancel` | ADMIN | - | `BookingResponse` | 200 |
| PATCH | `/{id}/complete` | ADMIN | - | `BookingResponse` | 200 |

No pagination, search, or date-range filter parameters. No resource availability conflict check is implemented.

## Payments - 6 endpoints

Base path: `/api/v1/payments`

| Method | Path | Access | Request | Response | Success |
| --- | --- | --- | --- | --- | --- |
| POST | `` | ADMIN | `PaymentRequest` | `PaymentResponse` | 201 |
| GET | `` | STAFF+ | - | `List<PaymentResponse>` | 200 |
| GET | `/{id}` | STAFF+ | - | `PaymentResponse` | 200 |
| GET | `/booking/{bookingId}` | STAFF+ | - | `List<PaymentResponse>` | 200 |
| GET | `/booking/{bookingId}/summary` | STAFF+ | - | `PaymentSummaryResponse` | 200 |
| PATCH | `/{id}/status` | ADMIN | `PaymentStatusRequest` | `PaymentResponse` | 200 |

No pagination or filter parameters. Only `SUCCESS -> REFUNDED` status change is permitted.

## Expenses - 15 endpoints

Base path: `/api/v1/expenses` - all endpoints `ADMIN`.

| Method | Path | Request | Response | Success |
| --- | --- | --- | --- | --- |
| POST | `` | `ExpenseRequest` | `ExpenseResponse` | 201 |
| GET | `` | - | `List<ExpenseResponse>` | 200 |
| GET | `/{id}` | - | `ExpenseResponse` | 200 |
| PUT | `/{id}` | `ExpenseUpdateRequest` | `ExpenseResponse` | 200 |
| DELETE | `/{id}` | - | none | 204 |
| GET | `/category/{category}` | - | `List<ExpenseResponse>` | 200 |
| GET | `/status/{status}` | - | `List<ExpenseResponse>` | 200 |
| GET | `/payment-method/{paymentMethod}` | - | `List<ExpenseResponse>` | 200 |
| GET | `/date-range?startDate=&endDate=` | - | `List<ExpenseResponse>` | 200 |
| GET | `/booking/{bookingId}` | - | `List<ExpenseResponse>` | 200 |
| PATCH | `/{id}/status` | `ExpenseStatusUpdateRequest` | `ExpenseResponse` | 200 |
| GET | `/summary` | - | `ExpenseSummaryResponse` | 200 |
| GET | `/summary/daily` | - | `List<ExpenseDailySummaryResponse>` | 200 |
| GET | `/summary/monthly` | - | `List<ExpenseMonthlySummaryResponse>` | 200 |
| GET | `/summary/yearly` | - | `List<ExpenseYearlySummaryResponse>` | 200 |

`category`, `status`, and `paymentMethod` are path variables; `startDate` and `endDate` are ISO dates.

## Gallery - 14 endpoints

Base path: `/api/v1/gallery`

| Method | Path | Access | Request | Response | Success |
| --- | --- | --- | --- | --- | --- |
| POST | `` | ADMIN | `GalleryImageRequest` | `GalleryImageResponse` | 201 |
| GET | `/admin?page=&size=` | ADMIN | - | `List<GalleryImageResponse>` | 200 |
| GET | `/admin/{id}` | ADMIN | - | `GalleryImageResponse` | 200 |
| PUT | `/admin/{id}` | ADMIN | `GalleryImageUpdateRequest` | `GalleryImageResponse` | 200 |
| DELETE | `/admin/{id}` | ADMIN | - | none | 204 |
| PATCH | `/admin/{id}/publish` | ADMIN | - | `GalleryImageResponse` | 200 |
| PATCH | `/admin/{id}/unpublish` | ADMIN | - | `GalleryImageResponse` | 200 |
| PATCH | `/admin/{id}/featured` | ADMIN | `GalleryImageStatusRequest` | `GalleryImageResponse` | 200 |
| PATCH | `/admin/{id}/order` | ADMIN | `GalleryImageOrderRequest` | `GalleryImageResponse` | 200 |
| GET | `?page=&size=` | PUBLIC | - | `List<GalleryImageResponse>` | 200 |
| GET | `/{id}` | PUBLIC | - | `GalleryImageResponse` | 200 |
| GET | `/category/{category}?page=&size=` | PUBLIC | - | `List<GalleryImageResponse>` | 200 |
| GET | `/featured?page=&size=` | PUBLIC | - | `List<GalleryImageResponse>` | 200 |
| GET | `/search?title=&page=&size=` | PUBLIC | - | `List<GalleryImageResponse>` | 200 |

- `page` defaults to `0`, `size` defaults to `20`, maximum `size` is `100`.
- Public responses contain published images only.
- Image URLs must be Google Drive file URLs (`drive.google.com/file/d/{id}/view`).
- Public responses return a bare JSON array, not a Spring `Page`.

## Inventory - 15 endpoints

Base path: `/api/v1/inventory`

| Method | Path | Access | Request | Response | Success |
| --- | --- | --- | --- | --- | --- |
| POST | `` | ADMIN | `InventoryRequest` | `InventoryResponse` | 201 |
| GET | `` | STAFF+ | - | `List<InventoryResponse>` | 200 |
| GET | `/{id}` | STAFF+ | - | `InventoryResponse` | 200 |
| PUT | `/{id}` | ADMIN | `InventoryRequest` | `InventoryResponse` | 200 |
| DELETE | `/{id}` | ADMIN | - | none | 204 |
| GET | `/category/{category}` | STAFF+ | - | `List<InventoryResponse>` | 200 |
| GET | `/search?keyword=` | STAFF+ | - | `List<InventoryResponse>` | 200 |
| GET | `/low-stock` | STAFF+ | - | `List<InventoryResponse>` | 200 |
| POST | `/allocations` | STAFF+ | `InventoryAllocationRequest` | `InventoryAllocationResponse` | 201 |
| GET | `/allocations/booking/{bookingId}` | STAFF+ | - | `List<InventoryAllocationResponse>` | 200 |
| GET | `/allocations/item/{inventoryItemId}` | STAFF+ | - | `List<InventoryAllocationResponse>` | 200 |
| GET | `/allocations/{id}` | STAFF+ | - | `InventoryAllocationResponse` | 200 |
| PATCH | `/allocations/{id}/return` | STAFF+ | `InventoryReturnRequest` | `InventoryAllocationResponse` | 200 |
| PATCH | `/allocations/{id}/damage` | STAFF+ | `InventoryReturnRequest` | `InventoryAllocationResponse` | 200 |
| PATCH | `/allocations/{id}/loss` | STAFF+ | `InventoryReturnRequest` | `InventoryAllocationResponse` | 200 |

Allocation and return operations are the only write operations available to `ROLE_STAFF`. `category` is a free-text path variable. No pagination.

## Invoices - 16 endpoints

Base path: `/api/v1/invoices`

| Method | Path | Access | Request | Response | Success |
| --- | --- | --- | --- | --- | --- |
| POST | `` | ADMIN | `InvoiceRequest` | `InvoiceResponse` | 201 |
| POST | `/from-booking/{bookingId}` | ADMIN | `InvoiceFromBookingRequest` (optional body) | `InvoiceResponse` | 201 |
| GET | `` | STAFF+ | - | `Page<InvoiceResponse>` | 200 |
| GET | `/{id}` | STAFF+ | - | `InvoiceResponse` | 200 |
| GET | `/number/{invoiceNumber}` | STAFF+ | - | `InvoiceResponse` | 200 |
| GET | `/customer/{customerId}` | STAFF+ | - | `Page<InvoiceResponse>` | 200 |
| GET | `/booking/{bookingId}` | STAFF+ | - | `InvoiceResponse` | 200 |
| GET | `/status/{status}` | STAFF+ | - | `Page<InvoiceResponse>` | 200 |
| GET | `/date-range?startDate=&endDate=` | STAFF+ | - | `Page<InvoiceResponse>` | 200 |
| PUT | `/{id}` | ADMIN | `InvoiceRequest` | `InvoiceResponse` | 200 |
| PATCH | `/{id}/issue` | ADMIN | - | `InvoiceResponse` | 200 |
| PATCH | `/{id}/cancel` | ADMIN | - | `InvoiceResponse` | 200 |
| PATCH | `/{id}/payment-status` | ADMIN | - | `InvoiceResponse` | 200 |
| GET | `/outstanding` | STAFF+ | - | `List<InvoiceResponse>` | 200 |
| GET | `/summary` | STAFF+ | - | `InvoiceSummaryResponse` | 200 |
| GET | `/{id}/pdf` | STAFF+ | - | PDF bytes | 200 |

- Paginated endpoints accept Spring `Pageable` parameters: `page`, `size`, `sort`; default `size=20`, default sort `invoiceDate`.
- PDF response uses `Content-Type: application/pdf` and `Content-Disposition: attachment`.
- `/outstanding` returns a bare list (no pagination).

## Staff - 10 endpoints

Base path: `/api/v1/staff`

| Method | Path | Access | Request | Response | Success |
| --- | --- | --- | --- | --- | --- |
| POST | `` | ADMIN | `StaffRequest` | `StaffResponse` | 201 |
| GET | `` | STAFF+ | - | `List<StaffResponse>` | 200 |
| GET | `/search?name=` | STAFF+ | - | `List<StaffResponse>` | 200 |
| GET | `/designation/{designation}` | STAFF+ | - | `List<StaffResponse>` | 200 |
| GET | `/status/{status}` | STAFF+ | - | `List<StaffResponse>` | 200 |
| GET | `/summary` | STAFF+ | - | `StaffSummaryResponse` | 200 |
| GET | `/{id}` | STAFF+ | - | `StaffResponse` | 200 |
| PUT | `/{id}` | ADMIN | `StaffUpdateRequest` | `StaffResponse` | 200 |
| PATCH | `/{id}/status` | ADMIN | `StaffStatusUpdateRequest` | `StaffResponse` | 200 |
| DELETE | `/{id}` | ADMIN | - | none | 204 |

`salary` is omitted from `StaffResponse` for non-admin callers (`@JsonInclude(NON_NULL)`), and `totalSalary` is omitted from the summary for non-admins.

## Dashboard - 21 endpoints

Base path: `/api/v1/dashboard` - all endpoints `ADMIN`.

| Method | Path | Query parameters | Response |
| --- | --- | --- | --- |
| GET | `/overview` | - | `DashboardOverviewResponse` |
| GET | `/revenue/daily` | optional `startDate`, `endDate` | `RevenueSummaryResponse` |
| GET | `/revenue/weekly` | optional `startDate`, `endDate` | `RevenueSummaryResponse` |
| GET | `/revenue/monthly` | optional `startDate`, `endDate` | `RevenueSummaryResponse` |
| GET | `/revenue/yearly` | optional `startDate`, `endDate` | `RevenueSummaryResponse` |
| GET | `/revenue/custom` | required `startDate`, `endDate` | `RevenueSummaryResponse` |
| GET | `/expenses/daily` | optional `startDate`, `endDate` | `ExpenseSummaryResponse` |
| GET | `/expenses/monthly` | optional `startDate`, `endDate` | `ExpenseSummaryResponse` |
| GET | `/expenses/yearly` | optional `startDate`, `endDate` | `ExpenseSummaryResponse` |
| GET | `/expenses/by-category` | optional `startDate`, `endDate` | `List<ExpenseCategoryBreakdownResponse>` |
| GET | `/expenses/custom` | required `startDate`, `endDate` | `ExpenseSummaryResponse` |
| GET | `/profit-loss` | optional `startDate`, `endDate` | `ProfitLossResponse` |
| GET | `/bookings/summary` | - | `BookingAnalyticsResponse` |
| GET | `/bookings/monthly` | optional `startDate`, `endDate` | `List<BookingMonthlyResponse>` |
| GET | `/bookings/status` | - | `List<BookingStatusCountResponse>` |
| GET | `/bookings/upcoming` | `limit` (default 10, max 50) | `List<UpcomingBookingResponse>` |
| GET | `/customers/summary` | - | `CustomerAnalyticsResponse` |
| GET | `/customers/recent` | `limit` (default 10, max 50) | `List<RecentCustomerResponse>` |
| GET | `/inventory/summary` | - | `InventoryAnalyticsResponse` |
| GET | `/inventory/low-stock` | - | `List<LowStockItemResponse>` |
| GET | `/recent-activity` | `limit` (default 20, max 100) | `List<RecentActivityResponse>` |

Date parameters use ISO `yyyy-MM-dd`. `CUSTOM` period is only valid through the dedicated `/custom` endpoints.

## Related documentation

- `BACKEND_AUTH_SECURITY.md` - authentication flow, security matcher order, role matrix, findings.
- `BACKEND_API_CONTRACTS.md` - request/response DTOs, enums, error format, transition rules.
- `REACT_INTEGRATION_READINESS.md` - frontend integration guidance and gaps.
