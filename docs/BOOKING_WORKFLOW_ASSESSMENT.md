# Booking Workflow and Availability Assessment

> Analysis and documentation only. This document does not propose or authorize source-code changes.

This assessment covers the existing Booking, Enquiry, Customer, Service catalog, Inventory, Payment, Invoice and Staff modules, together with the relevant Flyway migrations and current security configuration.

Legend:
- **EXISTING** — verified from current backend source and migrations.
- **PROPOSED** — recommended future rule, not currently enforced.
- **DECISION** — requires explicit business approval before implementation.

## 1. Existing booking architecture

### 1.1 Core data model

`Booking` stores a single `LocalDate eventDate`, event type, event location, customer, optional enquiry link, booking number, notes, status and one or more `BookingService` entries.

Key existing fields:

- `booking_number` — unique and generated in code.
- `enquiry_id` — optional one-to-one link.
- `customer_id` — required foreign key.
- `event_type`, `event_date`, `event_location`, `notes` — descriptive fields.
- `total_amount` — computed from booking services.
- `status` — `PENDING`, `CONFIRMED`, `CANCELLED` or `COMPLETED`.
- `booking_services` — one-to-many, cascade all/orphan removal, each item links to a Service.

`BookingService` stores `service_id`, `agreed_price`, `quantiy` and computed `subtotal`. A booking can contain multiple distinct services, but duplicates of the same `service_id` under the same booking are rejected.

The backend does **not** model event start time, end time, duration, setup window, teardown window or multi-day events. `event_date` is date-only.

### 1.2 Booking status model

Current status values are:

- `PENDING`
- `CONFIRMED`
- `CANCELLED`
- `COMPLETED`

Current transitions:

| From       | To                  |
|-----------|---------------------|
| `PENDING` | `CONFIRMED`, `CANCELLED` |
| `CONFIRMED` | `COMPLETED`, `CANCELLED` |
| `CANCELLED` | none |
| `COMPLETED` | none |

The status transition map is defined in `BookingService` and is enforced directly by the service. Changing status by any other means is rejected.

### 1.3 Booking number generation

Booking numbers are generated at creation as:

```
VTH-YYYYMMDD-<8 uppercase random hex characters>
```

The generated value is unique in the database. There is no sequential numbering scheme.

### 1.4 Amount calculation

For each booking service:

- `agreedPrice` defaults to Service catalog `basePrice` when not supplied.
- Admin can supply a different agreed price.
- `quantity` must be at least 1.
- `subtotal = agreedPrice * quantity`, normalized to 2 decimal places using half-up rounding.
- Booking `totalAmount = sum(booking service subtotals)`.

The service catalog currently has a single decimal precision of 2 and no tax rules. Tax/discount calculation is handled only at invoice level.

## 2. Existing enquiry-to-booking workflow

### 2.1 Public enquiry creation

`POST /api/v1/enquiries` is public and accessible without authentication.

An enquiry stores:

- customer name, phone and optional email
- event type
- event date
- event location
- optional message
- one or more linked services under `serviceIds`
- optional `customerId` reference
- initial `EnquiryStatus.PENDING`

Important existing behavior:

- A public user is not required to create a customer account.
- A public user **can** pass an existing `customerId`; if it is valid, the enquiry is linked to that customer.
- No backend-side rate limiting, spam prevention, CAPTCHA or phone verification is currently implemented.
- No availability check is performed during enquiry creation.
- Service IDs are required, but Service `active` is not checked on the backend.

A public enquiry is therefore only a lead/request — not a reservation and not a booking.

### 2.2 Enquiry review and status

`EnquiryStatus` values are:

- `PENDING`
- `CONTACTED`
- `QUOTATION_SENT`
- `CONFIRMED`
- `REJECTED`

Current allowed enquiry transitions:

| From             | To                       |
|------------------|--------------------------|
| `PENDING`        | `CONTACTED`, `REJECTED`  |
| `CONTACTED`      | `QUOTATION_SENT`, `CONFIRMED`, `REJECTED` |
| `QUOTATION_SENT` | `CONFIRMED`, `REJECTED`  |
| `CONFIRMED`      | none |
| `REJECTED`       | none |

Linked customers are optional on enquiry creation. Administrators can later update an enquiry through the enquiries API to associate it with an existing customer.

### 2.3 Customer association

A `Booking.customer_id` is mandatory. The current booking service resolves the customer by ID and rejects booking creation if no matching Customer record exists.

For enquiries:

- Customer association is optional.
- `Enquiry` can be created without a customer if `customerId` is omitted.
- Enquiry-to-booking conversion requires the enquiry to already have a linked Customer.
- The Enquiry API does not automatically create a new Customer record from submitted enquiry details.

Administrators can create or modify Customer records through the customer module.

### 2.4 Enquiry-to-booking conversion

`POST /api/v1/enquiries/{enquiryId}/from-enquiry` is supported by `BookingService.createBookingFromEnquiry(...)`.

Current behavior:

- The enquiry must exist.
- Each enquiry can be converted into at most one booking; `Booking.enquiryId` is unique.
- Conversion is rejected if the enquiry is already linked to another booking.
- Conversion is allowed only from enquiry status:
  - `CONTACTED`
  - `QUOTATION_SENT`
  - `CONFIRMED`
- Conversion is rejected from `PENDING` or `REJECTED`.
- The enquiry must have at least one associated Service.
- The enquiry must have a linked Customer.
- The supplied service IDs, if any, must already belong to that enquiry.
- If no explicit services list is supplied, all enquiry services are copied with quantity 1.
- Agreed prices on the booking default to Service catalog base prices.
- The generated booking is created with `BookingStatus.CONFIRMED`.
- On successful conversion, the related `Enquiry` status is changed to `CONFIRMED`.

Important limitation: this conversion endpoint does **not** check date availability, current stock, staff availability or whether the services are still active.

## 3. Current API capabilities

### 3.1 Booking endpoints

The Booking Controller currently provides:

- `POST /api/v1/bookings` — create booking.
- `POST /api/v1/bookings/from-enquiry/{enquiryId}` — create booking from enquiry.
- `GET /api/v1/bookings` — list all bookings.
- `GET /api/v1/bookings/{id}` — get booking by ID.
- `GET /api/v1/bookings/number/{bookingNumber}` — get booking by booking number.
- `PUT /api/v1/bookings/{id}` — update booking.
- `PATCH /api/v1/bookings/{id}/status` — update status.
- `PATCH /api/v1/bookings/{id}/cancel` — cancel booking.
- `PATCH /api/v1/bookings/{id}/complete` — complete booking.

There is currently no public booking API and no dedicated availability endpoint.

### 3.2 Payment endpoints

The Payment Controller provides:

- `POST /api/v1/payments` — record payment.
- `GET /api/v1/payments` — list payments.
- `GET /api/v1/payments/{id}` — get payment by ID.
- `GET /api/v1/payments/booking/{bookingId}` — get payments for a booking.
- `GET /api/v1/payments/booking/{bookingId}/summary` — get payment summary for a booking.
- `PATCH /api/v1/payments/{id}/status` — update payment status.

All payment writes currently target a booking directly, not an invoice.

### 3.3 Invoice endpoints

The Invoice Controller provides booking-linked invoices:

- `POST /api/v1/invoices` — create invoice manually.
- `POST /api/v1/invoices/from-booking/{bookingId}` — generate invoice from booking.
- `GET /api/v1/invoices` — paginated invoice list.
- `GET /api/v1/invoices/{id}`, `/number/{invoiceNumber}` — get invoices.
- `GET /api/v1/invoices/customer/{customerId}` — get invoices by customer.
- `GET /api/v1/invoices/booking/{bookingId}` — get unique invoice for booking.
- `GET /api/v1/invoices/status/{status}` — filter invoices by status.
- `GET /api/v1/invoices/date-range` — filter by invoice date range.
- `PUT /api/v1/invoices/{id}` — update common invoice fields.
- `PATCH /api/v1/invoices/{id}/issue` — issue invoice.
- `PATCH /api/v1/invoices/{id}/cancel` — cancel invoice.
- `PATCH /api/v1/invoices/{id}/payment-status` — synchronize invoice payment values.
- `GET /api/v1/invoices/outstanding` — outstanding invoices.
- `GET /api/v1/invoices/summary` — invoice summary data.
- `GET /api/v1/invoices/{id}/pdf` — download PDF.

### 3.4 Inventory endpoints

The Inventory Controller provides:

- `POST /api/v1/inventory` — create item.
- `GET /api/v1/inventory` — list items.
- `GET /api/v1/inventory/{id}` — get item by ID.
- `PUT /api/v1/inventory/{id}` — update item.
- `DELETE /api/v1/inventory/{id}` — delete item.
- `GET /api/v1/inventory/category/{category}` — list by category.
- `GET /api/v1/inventory/search` — search items.
- `GET /api/v1/inventory/low-stock` — list low-stock items.
- `POST /api/v1/inventory/allocations` — allocate item to booking.
- `GET /api/v1/inventory/allocations/booking/{bookingId}` — list allocations by booking.
- `GET /api/v1/inventory/allocations/item/{inventoryItemId}` — list allocations by item.
- `PATCH /api/v1/inventory/allocations/{id}/return` — return allocation.
- `PATCH /api/v1/inventory/allocations/{id}/damage` — record damaged allocation.
- `PATCH /api/v1/inventory/allocations/{id}/loss` — record lost allocation.

## 4. Availability assessment

### 4.1 Existing bookings on a requested date

The database has `idx_bookings_event_date` on `bookings.event_date`.

However, the current repository does not define:

- `findByEventDate`
- `existsByEventDate`
- `countByEventDate`
- any available/booked-date query
- any booking-overlap query

The only current way an administrator can see bookings for a date is to fetch the entire bookings list and inspect/filter `eventDate` client-side or internally.

**Conclusion:** the database is indexed to make date search possible in future, but the backend currently does not implement date-specific availability.

### 4.2 Overlapping event time ranges

The current backend cannot detect overlapping time ranges because:

- `Booking` has no `eventStartTime`
- `Booking` has no `eventEndTime`
- `Booking` has no event duration
- Inventory allocations have no event time model
- There is no setup/teardown window

Even if a future feature could compare dates, time overlapping requires an event window model first.

**Conclusion:** not currently supported.

### 4.3 Service availability

Each service is a catalog item with `active=true/false`, `category`, `description` and `basePrice`.

Current behavior:

- `Service.active` is not checked during booking creation.
- `Service.active` is not checked during enquiry creation.
- Booking service quantities are stored, but not inherited directly from an inventory reservation.
- There is no service-level stock.
- There is no service-level date capacity.

**Conclusion:** the backend supports storing chosen services, but does not currently check real available capacity for a service.

### 4.4 Inventory availability

`InventoryItem` has a quantity accounting model:

```
totalQuantity =
  availableQuantity
  + allocatedQuantity
  + damagedQuantity
  + lostQuantity
```

Allocation creation reduces `availableQuantity` and increases `allocatedQuantity`.

Return/damage/loss actions update the relevant allocation and inventory item.

This is useful as a current-stock ledger. It is **not** a date-aware resource reservation system.

Current allocation limitations:

- It reserves stock immediately when an allocation is made.
- There is no future event date on the allocation itself.
- There is no front-load/quiet-period/hold concept.
- There is no resource calendar.
- It does not automatically infer inventory items from booking services.
- An admin can allocate any inventory item to any booking.
- Existing allocations can be prohibited only for `CANCELLED` bookings.
- It is possible to allocate to a `PENDING`, `CONFIRMED` or `COMPLETED` booking today.

**Conclusion:** current stock quantity is visible, but there is no true date-and-time-based resource availability.

### 4.5 Tent and decoration resource availability

The backend does not currently have a model that links Inventory Items to Service Catalog categories or services.

As a result:

- There is no automatic mapping from a booked tent/decoration service to the physical tent/decoration inventory required.
- There is no resource package or reservation bundle.
- There is no per-item date calendar.
- There is no automatic setup or teardown demand calculation.

The existing inventory module can record current stock of physical items, but it does not know which of those items are needed for which planned booking unless an administrator selects items manually.

### 4.6 Staff availability

The Staff module currently stores employees, employee code, designation, joining date and employment status.

It does not currently have:

- a `Staff` / `Booking` assignment table
- assignment dates or time windows
- role-based schedule availability
- leave-days or time-off model
- confirmation points or attendance model

Therefore staff scheduling availability is not currently supported.

### 4.7 Cancelled bookings

Current cancellation behavior:

- `PENDING` can be cancelled.
- `CONFIRMED` can be cancelled.
- `CANCELLED` and `COMPLETED` cannot be cancelled.
- `CANCELLED` bookings cannot be updated.
- Payment recording is blocked for cancelled bookings.
- Inventory allocation creation is blocked for cancelled bookings.
- Invoice creation is blocked for cancelled bookings.

Cancellation does **not** automatically release allocated inventory. Existing allocations remain until an administrator manually returns, damages, or records loss through the Inventory module.

**Conclusion:** status is a valid data mark for future availability filtering, but it is not an automatic operational release mechanism today.

### 4.8 Concurrent booking requests

Concurrency behavior by module:

- `Booking` creation is not locked or guarded by a unique date/resource constraint.
- Two bookings for the same event date and overlapping resources can both be created.
- `Enquiry` to booking conversion has a DB-level unique constraint on `enquiry_id`, so the same enquiry cannot result in two booking records.
- Inventory uses pessimistic database locks when creating, updating, returning, damaging or losing an allocation, preventing inventory quantity races.
- Booking date/resource conflicts are not protected by locking or DB constraints.

**Conclusion:** current backend is safe for inventory quantity changes, but not safe for date/resource-based availability or overlapping bookings.

## 5. Inventory relationship

The inventory module is strongly linked to bookings but is also completely decoupled from service catalog.

At creation, an inventory allocation requires:

- a valid `bookingId`
- a valid `inventoryItemId`
- an `allocatedQuantity`
- optional notes

It reduces available stock and creates an allocation history record.

At return time, administrators can:

- return units to available stock
- mark units as damaged
- mark units as lost

Damage or loss reduces allocation outstanding quantity but causes item stock to appear as `damagedQuantity` or `lostQuantity`, not available stock.

The existing design intentionally preserves allocation history even after allocations have been completed.

Inventory item deletion is prevented if any allocation history exists for that item.

## 6. Payment and invoice relationships

Payment records currently reference a booking:

```
Payment -> Booking
```

Invoice records reference both:

```
Invoice -> Booking
Invoice -> Customer
```

Payment does not currently contain an `invoice_id` field. Therefore an invoice and its payment are related indirectly through the same booking.

Current business behavior:

- A successful payment contributes to booking paid amount.
- Invoice `amountPaid` is synchronized from successful payments for the same booking.
- Invoice `balanceDue` is calculated from invoice total minus payments counted against the associated booking.
- Invoice payment status is derived from these payment totals.
- Invoice status can become paid, partially paid or overdue depending on payment amount and due date.

There is currently no line-level relation between a payment and a specific invoice line item.

## 7. Security restrictions

Current public endpoints include:

- `POST /api/v1/auth/login`
- `POST /api/v1/enquiries`
- `GET /api/v1/services`
- `GET /api/v1/services/**`
- `GET /api/v1/gallery`
- `GET /api/v1/gallery/**`

By contrast:

- All booking read APIs (`GET /api/v1/bookings`, booking by ID, booking by number) are accessible only by `ADMIN` or `STAFF`.
- All booking write APIs (`POST`, `PUT`, `PATCH`) are accessible only by `ADMIN`.
- All payment, invoice, inventory, enquiry, customer and staff APIs are similarly restricted according to role.
- Customer, Enquiry, Booking, Payment, Invoice and Dashboard write operations are ADMIN-only.
- Inventory read is ADMIN or STAFF.
- Inventory allocation create/return/damage/loss is ADMIN or STAFF.
- Enquiry creation is public, but enquiry management is ADMIN.

The backend currently supports two internal roles:

- `ROLE_ADMIN`
- `ROLE_STAFF`

There is no `ROLE_CUSTOMER`.

## 8. Customer authentication decision

### Option A — Guest enquiry followed by admin-managed booking

**Backend changes needed:**
- Future availability endpoint/service, if date-based opening is to be exposed to admin.
- Stronger validation of public enquiry input and abuse controls.
- Optional explicit rule to prevent public supplied `customerId`.

**Security implications:**
- Smallest new attack surface.
- Keeps booking/payment resources admin-only.
- No new customer-facing login.
- Still needs rate limiting/CAPTCHA or equivalent to avoid public enquiry spam.

**Frontend changes needed:**
- Current_website already supports public enquiry submission after Services/Gallery/Contact integrations.
- Can show confirmation that enquiry was submitted, not that booking was confirmed.
- Admin uses backend/admin portal to review and manage the booking.

**Operational complexity:**
- Lowest backend complexity.
- Highest day-to-day dependence on admin staff.
- Excellent fit for small event businesses where direct contact / WhatsApp / phone follow-up is normal.

### Option B — Customer account registration and self-service booking

**Backend changes needed:**
- New `ROLE_CUSTOMER`
- customer login/registration
- email/phone verification
- password reset
- protected customer profile
- customer villae / booking history
- customer create booking API
- booking approval workflow
- availability API
- payment/invoice view API
- security configuration changes

**Security implications:**
- Larger attack surface.
- Login security, password recovery and identity verification become important.
- Requires role and multi-tenant access design.
- Public self-booking can create invalid or conflicting reservations without human review unless carefully enforced.

**Frontend changes needed:**
- login / registration
- password reset
- customer profile
- customer booking dashboard
- availability selection
- status tracking
- payments/invoices

**Operational complexity:**
- Highest complexity.
- Requires support, fraud prevention, data privacy control and customer identity verification.

### Option C — Guest booking request followed by admin confirmation

**Backend changes needed:**
- A new public booking request API/data model.
- validation and moderation queue.
- administrative confirmation flow.
- stock/resource holding model.

**Security implications:**
- signficantly more exposed than A.
- Needs strong abuse and rate limiting.
- Does not naturally provide customer identity.
- Confirmations can be ambiguous without customer identity or verified phone/email.

**Frontend changes needed:**
- public booking request form.
- request status tracking.
- likely admin assistant interface.
- maybe customer-facing confirmation view.

**Operational complexity:**
- Medium to high.
- Requires human moderation.
- Then still needs backend/availability logic.

### Recommended approach for current business

**Recommended: use Option A — Guest enquiry followed by admin-managed booking.**

It aligns with the current:

- no-customer-role backend,
- admin/security model,
- direct customer contact pattern,
- completed contact/enquiry integration,
- existing enquiry-to-booking support.

Option B should only be pursued if customer self-service demand and business scale justify the overhead. Option C should only be considered after a proper availability system exists; otherwise it creates more risk and ambiguity than it solves.

## 9. Proposed customer workflow

The following is proposed, not currently fully implemented:

1. Customer submits an enquiry without registering.
   - Uses the existing public enquiry endpoint.
   - Status begins `PENDING`.
2. Admin reviews the enquiry.
   - Admin validates identity and intent.
   - Admin changes enquiry status.
   - Admin creates or links a Customer record.
3. Admin checks availability.
   - Today this is manual: inspect service, booking and inventory data.
   - Future: a dedicated availability service would be required.
4. Admin creates or approves booking.
   - Existing enquiry-to-booking conversion is admin-only.
   - It sets Booking status `CONFIRMED`.
5. Inventory is allocated.
   - Current system allows this now.
   - Proposed stage: allocate after booking is confirmed and resource list is final.
6. Payment is recorded through the Payment module.
   - Current payment module stays as the system of record for payment.
   - Do not duplicate payment logic elsewhere.
7. Invoice is generated through the Invoice module.
   - Existing invoice module remains as the system of record for invoice.
   - Do not duplicate invoice logic elsewhere.
8. Event execution and closure.
   - Propose that booking complete should happen only after inventory has been returned or resolved.
   - Current backend does not yet enforce this.
9. Cancellation.
   - Booking can be cancelled using the existing status transitions.
   - All allocated inventory must be manually returned/damaged/lost.
   - Payment refunds and invoice cancellation require existing payment/invoice module.

## 10. Recommended business rules

These are proposals. They should be validated by the business before implementation.

| Rule | Type | Notes |
|------|------|-------|
| Enquiry submission should remain public without customer accounts. | **PROPOSED** | Matches current model. |
| Public enquiry should not accept or trust public-supplied `customerId`. | **PROPOSED** | Avoid possible customer-link abuse. Future validation should be considered. |
| Enquiry should not be converted into a booking before customer is associated. | **EXISTING** | Backend already requires this. |
| Enquiry should only be converted after legitimate quotation/approval stage. | **PROPOSED** | Likely `CONFIRMED` status is safest. |
| Booking should not be created without checking event/resource availability. | **PROPOSED** | Not currently supported. |
| Inventory allocation should happen only after booking is confirmed and resource plan is approved. | **PROPOSED** | Needs business stage definition. |
| Inventory allocation should not be allowed to PENDING or COMPLETED bookings. | **PROPOSED** | Current code only blocks CANCELLED. |
| Booking completion should be blocked until inventory is fully returned or resolved. | **PROPOSED** | Current backend does not enforce this. |
| Payment should move through existing Payment module only. | **EXISTING/PROPOSED** | No duplication. |
| Invoice should move through existing Invoice module only. | **EXISTING/PROPOSED** | No duplication. |
| Payment may be recorded before invoice issue because Payment is booking-linked. | **EXISTING** | Verified from source. |
| Booking cancellation should not automatically refund money. | **DECISION** | Business needs cancellation/refund policy. |
| Booking cancellation should trigger return/damage/loss handling. | **DECISION** | Currently only manual. |
| Booking cancellation should force admin confirmation before resources are released. | **DECISION** | Should be defined as workflow. |
| Deliverable stage `COMPLETED` should be allowed only after invoice/payment/inventory state is acceptable. | **DECISION** | Needs business policy. |
| Staff scheduling should be tracked only if the business wants resource-level scheduling. | **DECISION** | Currently absent backend feature. |

## 11. Missing backend capabilities

The following are not currently implemented or not currently exposed:

1. Dedicated availability endpoint.
2. Date-aware booking query.
3. Overlap-aware event time windows.
4. Resource/inventory calendar.
5. Service-to-inventory resource mapping.
6. Per-service or per-item quantity capacity.
7. Staff assignment/event scheduling.
8. Automatic cancellation resource release.
9. Automatic booking-status side effects.
10. Payment-to-invoice strict linkage.
11. Bookingненhance to completion based on inventory or payment state.
12. Semantic conflict handling on some DataIntegrityViolationException races.
13. Customer uniqueness or identity controls.
14. Spam/abuse controls on public enquiry.

## 12. Required future implementation tasks

The following tasks should be addressed after business approval. They are not part of this assessment.

1. Decide event-day model:
   - date-only vs date+time
   - setup/teardown windows
   - multi-day events
2. Design availability query/domain model:
   - blocked dates
   - resource capacity
   - event date/time overlap
3. Introduce resource mapping:
   - Service Catalog -> InventoryItem category/quantity
   - dynamic service-to-inventory needs
   - tent/decoration resource categories
4. Introduce staff assignment model:
   - event assignment
   - availability calendar
   - leave/time off
5. Decide booking statuses and side effects:
   - PENDING/CONFIRMED/COMPLETED/CANCELLED gating
   - inventory release rules
6. Implement inventory temporal reservations:
   - event_date-aware allocations
   - setup/delivery/on-site/teardown windows
   - automatic/manual release rules
7. Introduce book-to-payment/invoice gates:
   - payable advance required?
   - invoice issue stage?
   - completion gating?
8. Decide payment and invoice linkage rules:
   - keep booking-level payments
   - optionally relate payments to invoices
9. Decide security model:
   - stay with ADMIN/STAFF internal-only
   - define admin vs staff responsibilities
   - eventually introduce/or not introduce CUSTOMER role
10. Add functional/admin authorization rules without modifying current public enquiry behavior.

## 13. Summary

The backend already provides a usable booking shell:

- public enquiry creation,
- enquiry status workflow,
- customer link,
- enquiry-to-booking conversion,
- booking lifecycle,
- booking services with quantity and agreed price,
- inventory allocation,
- booking-linked payments,
- booking-linked invoices.

However, it is not yet a robust availability or scheduling system. There is currently no event time model, no resource calendar, no service-to-inventory mapping and no automatic cancellation/return workflow. Consequently, any future customer-booking feature should be gated behind real availability planning and business approval before being exposed publicly.

For the current Vivek Tent House business model, the safest customer path remains **guest enquiry followed by admin-managed booking (Option A)**.
