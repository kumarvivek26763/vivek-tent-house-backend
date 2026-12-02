# Vivek Tent House - API Contracts

Source of truth: DTO classes, enum classes, and module exception handlers.

## Global conventions

| Concern | Convention |
| --- | --- |
| JSON keys | lowerCamelCase |
| Dates | ISO `yyyy-MM-dd` (`LocalDate`) |
| Timestamps | ISO local date-time, no timezone (`LocalDateTime`) |
| Money | JSON number, `BigDecimal`, 2 decimal places |
| IDs | JSON number (`Long`) |
| Auth header | `Authorization: Bearer <token>` |
| Pagination | Spring `Page` slice (`content`, `pageable`, `totalElements`, `totalPages`, etc.) |
| Timezone | Server/DB local time; no UTC offset is emitted |

Money is serialized as a JSON number, not a string. JavaScript clients should format with care and avoid floating-point arithmetic for totals.

## Error envelope

Most errors return:

```json
{
  "timestamp": "2026-11-06T10:15:30",
  "status": 400,
  "error": "Bad Request",
  "message": "validation failed",
  "path": "/api/v1/bookings"
}
```

Bean validation errors additionally include `fieldErrors`:

```json
{
  "timestamp": "2026-11-06T10:15:30",
  "status": 400,
  "error": "Bad Request",
  "message": "validation failed",
  "path": "/api/v1/bookings",
  "fieldErrors": {
    "customerId": "must not be null",
    "services": "At least one service must be booked"
  }
}
```

### Error status mapping

| Condition | Status |
| --- | --- |
| Entity not found | 404 |
| Bean validation failure | 400 |
| Malformed/unreadable JSON body | 400 |
| Missing or mismatched request parameter | 400 |
| Invalid domain request | 400 |
| Duplicate resource | 409 |
| Invalid status transition | 409 |
| Booking/payment/inventory/invoice/expense conflict | 409 |
| Data integrity violation | 409 |
| Concurrent inventory mutation | 409 |
| Invoice PDF generation failure | 500 |
| Unauthicated | 401 |
| Insufficient role | 403 |

## Auth DTOs

### RegisterRequest

Used only by `POST /api/v1/auth/register`, which requires `ROLE_ADMIN` and creates a `ROLE_STAFF` account. There is no role field; any supplied `role`/`roles` properties are ignored. The response is `UserResponse`, not `AuthResponse`.

| Field | Type | Rules |
| --- | --- | --- |
| `name` | string | required, max 100 |
| `email` | string | required, valid email, max 150 |
| `password` | string | required, 8-72 chars, at least one letter and one digit |

### LoginRequest

| Field | Type | Rules |
| --- | --- | --- |
| `email` | string | required, valid email |
| `password` | string | required |

### AuthResponse

| Field | Type |
| --- | --- |
| `token` | string |
| `tokenType` | string |
| `expiresIn` | number |
| `user` | `UserResponse` |

### UserResponse

| Field | Type |
| --- | --- |
| `id` | number |
| `name` | string |
| `email` | string |
| `enabled` | boolean |
| `roles` | array of role name |
| `createdAt` | timestamp |
| `updatedAt` | timestamp |

## Customer DTOs

### CustomerRequest

| Field | Type | Rules |
| --- | --- | --- |
| `name` | string | required, max 100 |
| `phone` | string | required, max 15 |
| `email` | string | valid email, max 150, optional |
| `address` | string | optional, no max |

### CustomerResponse

`id`, `name`, `phone`, `email`, `address`, `createdAt`, `updatedAt`.

## Service DTOs

### ServiceRequest

| Field | Type | Rules |
| --- | --- | --- |
| `name` | string | required, max 100 |
| `description` | string | max 5000 |
| `basePrice` | number | required, >= 0.00 |
| `category` | string | required, max 100 |
| `active` | boolean | required |
| `imageUrl` | string | max 255 |

### ServiceStatusRequest

`active` (boolean, required).

### ServiceResponse

`id`, `name`, `description`, `basePrice`, `category`, `active`, `imageUrl`, `createdAt`, `updatedAt`.

## Enquiry DTOs

### EnquiryRequest

| Field | Type | Rules |
| --- | --- | --- |
| `customerId` | number | optional |
| `customerName` | string | required, max 100 |
| `customerPhone` | string | required, max 15 |
| `customerEmail` | string | valid email, max 150, optional |
| `eventType` | string | required, max 100 |
| `eventDate` | date | required |
| `eventLocation` | string | required, max 255 |
| `message` | string | max 5000 |
| `serviceIds` | array of numbers | non-empty, no null elements |

### EnquiryStatusRequest

`status` (`EnquiryStatus`, required).

### EnquiryResponse

`id`, `customerId`, `customerName`, `customerPhone`, `customerEmail`, `eventType`, `eventDate`, `eventLocation`, `message`, `status`, `services` (`ServiceResponse[]`), `createdAt`, `updatedAt`.

## Booking DTOs

### BookingRequest

| Field | Type | Rules |
| --- | --- | --- |
| `customerId` | number | required |
| `eventType` | string | required, max 100 |
| `eventDate` | date | required |
| `eventLocation` | string | required, max 255 |
| `notes` | string | max 5000 |
| `services` | array of `BookingServiceRequest` | non-empty |

### BookingServiceRequest

| Field | Type | Rules |
| --- | --- | --- |
| `serviceId` | number | required |
| `agreedPrice` | number | >= 0.00, max 10 integer / 2 decimal digits |
| `quantity` | number | required, >= 1 |

### BookingFromEnquiryRequest

| Field | Type | Rules |
| --- | --- | --- |
| `notes` | string | max 5000 |
| `services` | array of `BookingServiceRequest` | optional |

The request body itself is optional for `POST /bookings/from-enquiry/{enquiryId}`.

### BookingStatusRequest

`status` (`BookingStatus`, required).

### BookingResponse

`id`, `bookingNumber`, `enquiryId`, `customerId`, `customerName`, `customerPhone`, `customerEmail`, `eventType`, `eventDate`, `eventLocation`, `totalAmount`, `status`, `notes`, `services` (`BookingServiceResponse[]`), `createdAt`, `updatedAt`.

### BookingServiceResponse

`id`, `serviceId`, `serviceName`, `serviceCategory`, `agreedPrice`, `quantity`, `subtotal`.

## Payment DTOs

### PaymentRequest

| Field | Type | Rules |
| --- | --- | --- |
| `bookingId` | number | required |
| `amount` | number | required, >= 0.01, max 10 integer / 2 decimal digits |
| `paymentType` | enum | required |
| `paymentMethod` | enum | required |
| `paymentStatus` | enum | optional; defaults to `SUCCESS`; `REFUNDED` is not allowed on creation |
| `transactionReference` | string | max 150 |
| `notes` | string | max 5000 |

### PaymentStatusRequest

`status` (`PaymentStatus`, required).

### PaymentResponse

`id`, `bookingId`, `bookingNumber`, `amount`, `paymentType`, `paymentMethod`, `paymentStatus`, `transactionReference`, `notes`, `paymentDate`, `createdAt`, `updatedAt`.

### PaymentSummaryResponse

`bookingId`, `bookingNumber`, `bookingTotalAmount`, `totalSuccessfulPayments`, `remainingBalance`, `paymentStatus` (`UNPAID`, `PARTIALLY_PAID`, `PAID`, `OVERPAID`).

## Expense DTOs

### ExpenseRequest

| Field | Type | Rules |
| --- | --- | --- |
| `title` | string | required, max 150 |
| `description` | string | max 5000 |
| `category` | enum | required |
| `amount` | number | required, >= 0.01, max 10 integer / 2 decimal digits |
| `expenseDate` | date | required |
| `paymentMethod` | enum | optional |
| `paymentStatus` | enum | optional |
| `receiptUrl` | string | max 1000 |
| `bookingId` | number | optional |
| `notes` | string | max 5000 |

### ExpenseUpdateRequest

`title`, `description`, `category`, `amount`, `expenseDate`, `paymentMethod`, `receiptUrl`, `bookingId`, `notes`. Status is changed only through `PATCH /expenses/{id}/status`.

### ExpenseStatusUpdateRequest

`status` (`ExpenseStatus`, required).

### ExpenseResponse

`id`, `title`, `description`, `category`, `amount`, `expenseDate`, `paymentMethod`, `paymentStatus`, `receiptUrl`, `bookingId`, `bookingNumber`, `notes`, `createdAt`, `updatedAt`.

### ExpenseSummaryResponse

`totalAmount`, `totalPaid`, `totalPending`, `totalExpenseCount`, `paidExpenseCount`, `pendingExpenseCount`, `cancelledExpenseCount`, `categoryBreakdown` (`ExpenseCategorySummary[]`).

Daily summary: `date`, `totalPaid`, `totalPending`, `expenseCount`.

Monthly summary: `year`, `month`, `totalAmount`, `totalPaid`, `totalPending`, `expenseCount`.

Yearly summary: `year`, `totalAmount`, `totalPaid`, `totalPending`, `expenseCount`.

## Gallery DTOs

### GalleryImageRequest

| Field | Type | Rules |
| --- | --- | --- |
| `title` | string | required, max 150 |
| `description` | string | max 5000 |
| `category` | enum | required |
| `imageUrl` | string | required, max 1000, Google Drive file URL |
| `featured` | boolean | optional |
| `displayOrder` | number | >= 0, optional |

### GalleryImageUpdateRequest

Same fields as `GalleryImageRequest`.

### GalleryImageStatusRequest

`featured` (boolean, required).

### GalleryImageOrderRequest

`displayOrder` (number, required, >= 0).

### GalleryImageResponse

`id`, `title`, `description`, `category`, `imageUrl`, `driveFileId`, `featured`, `published`, `displayOrder`, `createdAt`, `updatedAt`.

Supported `imageUrl` forms are Google Drive file URLs such as `https://drive.google.com/file/d/{id}/view`. The backend extracts `driveFileId` and builds the display URL `https://drive.google.com/uc?export=view&id={id}`.

## Inventory DTOs

### InventoryRequest

| Field | Type | Rules |
| --- | --- | --- |
| `name` | string | required, max 150 |
| `category` | string | required, max 100 |
| `description` | string | max 5000 |
| `totalQuantity` | number | required, 1-1,000,000 |
| `unit` | string | max 30 |
| `lowStockThreshold` | number | required, 0-1,000,000 |
| `conditionStatus` | enum | optional |

### InventoryAllocationRequest

| Field | Type | Rules |
| --- | --- | --- |
| `bookingId` | number | required |
| `inventoryItemId` | number | required |
| `allocatedQuantity` | number | required, 1-1,000,000 |
| `notes` | string | max 5000 |

### InventoryReturnRequest

| Field | Type | Rules |
| --- | --- | --- |
| `quantity` | number | required, 1-1,000,000 |
| `notes` | string | max 5000 |

Used by all three operations: return, damage, and loss.

### InventoryResponse

`id`, `name`, `category`, `description`, `totalQuantity`, `availableQuantity`, `allocatedQuantity`, `damagedQuantity`, `lostQuantity`, `unit`, `lowStockThreshold`, `conditionStatus`, `lowStock`, `createdAt`, `updatedAt`.

### InventoryAllocationResponse

`id`, `bookingId`, `bookingNumber`, `inventoryItemId`, `inventoryItemName`, `allocatedQuantity`, `returnedQuantity`, `damagedQuantity`, `lostQuantity`, `outstandingQuantity`, `allocationStatus`, `allocatedAt`, `returnedAt`, `notes`.

## Invoice DTOs

### InvoiceRequest

| Field | Type | Rules |
| --- | --- | --- |
| `customerId` | number | required |
| `bookingId` | number | required |
| `invoiceDate` | date | required |
| `dueDate` | date | optional |
| `discountAmount` | number | >= 0.00, max 10 integer / 2 decimal digits |
| `taxAmount` | number | >= 0.00, max 10 integer / 2 decimal digits |
| `notes` | string | max 5000 |
| `items` | array of `InvoiceItemRequest` | non-empty |

### InvoiceItemRequest

| Field | Type | Rules |
| --- | --- | --- |
| `description` | string | required, max 255 |
| `quantity` | number | required, >= 1 |
| `unitPrice` | number | required, >= 0.00, max 10 integer / 2 decimal digits |

### InvoiceFromBookingRequest

`invoiceDate`, `dueDate`, `discountAmount`, `taxAmount`, `notes`. Body itself is optional.

### InvoiceResponse

`id`, `invoiceNumber`, `customerId`, `customerName`, `customerPhone`, `customerEmail`, `customerAddress`, `bookingId`, `bookingNumber`, `eventType`, `eventDate`, `eventLocation`, `invoiceDate`, `dueDate`, `subtotal`, `discountAmount`, `taxAmount`, `totalAmount`, `amountPaid`, `balanceDue`, `status`, `notes`, `items` (`InvoiceItemResponse[]`), `createdAt`, `updatedAt`.

### InvoiceItemResponse

`id`, `description`, `quantity`, `unitPrice`, `lineTotal`.

### InvoiceSummaryResponse

`totalInvoices`, `draftCount`, `issuedCount`, `partiallyPaidCount`, `paidCount`, `overdueCount`, `cancelledCount`, `outstandingInvoiceCount`, `totalInvoicedAmount`, `totalPaidAmount`, `totalOutstandingAmount`.

## Staff DTOs

### StaffRequest

| Field | Type | Rules |
| --- | --- | --- |
| `employeeCode` | string | required, max 30, letters/digits/underscore/hyphen |
| `fullName` | string | required, max 150 |
| `phone` | string | required, max 15, `^\+?[0-9]{10,14}$` |
| `email` | string | valid email, max 150, optional |
| `address` | string | max 5000 |
| `designation` | string | required, max 100 |
| `joiningDate` | date | required, past or present |
| `employmentStatus` | enum | optional |
| `salary` | number | >= 0, max 8 integer / 2 decimal digits |

### StaffUpdateRequest

`fullName`, `phone`, `email`, `address`, `designation`, `joiningDate`, `employmentStatus`, `salary`. `employeeCode` is immutable after creation.

### StaffStatusUpdateRequest

`status` (`EmploymentStatus`, required).

### StaffResponse

`id`, `employeeCode`, `fullName`, `phone`, `email`, `address`, `designation`, `joiningDate`, `employmentStatus`, `salary`, `createdAt`, `updatedAt`.

`salary` is omitted from JSON for non-admin callers.

### StaffSummaryResponse

`totalStaff`, `activeStaff`, `inactiveStaff`, `terminatedStaff`, `totalSalary`. `totalSalary` is omitted for non-admins.

## Dashboard DTOs

### DashboardOverviewResponse

`totalCustomers`, `totalBookings`, `activeStaff`, `totalInventoryItems`, `totalInvoices`, `totalRevenue`, `paidRevenue`, `pendingPayments`, `totalExpenses`, `pendingExpenses`, `outstandingInvoiceAmount`, `inventoryLowStockItems`, `pendingEnquiries`, `confirmedBookings`, `completedBookings`.

### RevenueSummaryResponse

`period`, `startDate`, `endDate`, `totalRevenue`, `paymentCount`, `data` (`ChartDataResponse[]`).

`ChartDataResponse`: `label`, `periodStart`, `periodEnd`, `amount`, `count`.

### ExpenseSummaryResponse (dashboard)

`period`, `startDate`, `endDate`, `totalPaid`, `totalPending`, `totalExpenses`, `expenseCount`, `data` (`ExpenseChartDataResponse[]`).

`ExpenseChartDataResponse`: `label`, `periodStart`, `periodEnd`, `paidAmount`, `pendingAmount`, `totalAmount`, `expenseCount`.

### ExpenseCategoryBreakdownResponse

`category`, `paidAmount`, `pendingAmount`, `totalAmount`, `expenseCount`.

### ProfitLossResponse

`startDate`, `endDate`, `cashReceivedRevenue`, `paidBusinessExpenses`, `netOperatingProfit`, `pendingCustomerPayments`, `unpaidBusinessExpenses`, `basis`.

### BookingAnalyticsResponse

`totalBookings`, `pendingBookings`, `confirmedBookings`, `completedBookings`, `cancelledBookings`, `totalBookingValue`, `popularServices` (`PopularServiceResponse[]`).

`PopularServiceResponse`: `serviceId`, `serviceName`, `category`, `bookingCount`, `totalQuantity`, `totalValue`.

### BookingMonthlyResponse

`label`, `periodStart`, `periodEnd`, `bookingCount`, `totalValue`.

### BookingStatusCountResponse

`status`, `count`.

### UpcomingBookingResponse

`id`, `bookingNumber`, `customerName`, `eventType`, `eventDate`, `eventLocation`, `status`, `totalAmount`.

### CustomerAnalyticsResponse

`totalCustomers`, `repeatCustomers`, `repeatCustomerRate`, `newCustomersThisMonth`, `newCustomersByMonth` (`ChartDataResponse[]`).

### RecentCustomerResponse

`id`, `name`, `phone`, `createdAt`.

### InventoryAnalyticsResponse

`totalItems`, `totalQuantity`, `availableQuantity`, `allocatedQuantity`, `damagedQuantity`, `lostQuantity`, `lowStockItems`, `activeAllocations`.

### LowStockItemResponse

`id`, `name`, `category`, `availableQuantity`, `lowStockThreshold`, `unit`.

### RecentActivityResponse

`type`, `description`, `referenceId`, `referenceNumber`, `occurredAt`.

## Enums

| Enum | Values |
| --- | --- |
| `RoleName` | `ROLE_ADMIN`, `ROLE_STAFF` |
| `BookingStatus` | `PENDING`, `CONFIRMED`, `CANCELLED`, `COMPLETED` |
| `EnquiryStatus` | `PENDING`, `CONTACTED`, `QUOTATION_SENT`, `CONFIRMED`, `REJECTED` |
| `InvoiceStatus` | `DRAFT`, `ISSUED`, `PARTIALLY_PAID`, `PAID`, `OVERDUE`, `CANCELLED` |
| `PaymentType` | `ADVANCE`, `PARTIAL`, `FINAL` |
| `PaymentStatus` | `SUCCESS`, `FAILED`, `REFUNDED` |
| `PaymentSummaryStatus` | `UNPAID`, `PARTIALLY_PAID`, `PAID`, `OVERPAID` |
| `PaymentMethod` (payment) | `CASH`, `UPI`, `BANK_TRANSFER` |
| `PaymentMethod` (expense) | `CASH`, `UPI`, `BANK_TRANSFER`, `CARD`, `OTHER` |
| `ExpenseCategory` | `LABOUR`, `TRANSPORTATION`, `MATERIAL`, `ELECTRICITY`, `MAINTENANCE`, `FOOD`, `RENT`, `INVENTORY_PURCHASE`, `OTHER` |
| `ExpenseStatus` | `PAID`, `PENDING`, `CANCELLED` |
| `InventoryCondition` | `GOOD`, `DAMAGED`, `UNDER_MAINTENANCE`, `RETIRED` |
| `AllocationStatus` | `ALLOCATED`, `PARTIALLY_RETURNED`, `RETURNED`, `CLOSED` |
| `GalleryCategory` | `WEDDING`, `RECEPTION`, `BIRTHDAY`, `ANNIVERSARY`, `ENGAGEMENT`, `BABY_SHOWER`, `CORPORATE`, `OTHER` |
| `EmploymentStatus` | `ACTIVE`, `INACTIVE`, `TERMINATED` |
| `AnalyticsPeriod` | `DAILY`, `WEEKLY`, `MONTHLY`, `YEARLY`, `CUSTOM` |

## Status transition rules

### Enquiry

| From | Allowed to |
| --- | --- |
| `PENDING` | `CONTACTED`, `REJECTED` |
| `CONTACTED` | `QUOTATION_SENT`, `CONFIRMED`, `REJECTED` |
| `QUOTATION_SENT` | `CONFIRMED`, `REJECTED` |

Terminal: `CONFIRMED`, `REJECTED`.

### Booking

| From | Allowed to |
| --- | --- |
| `PENDING` | `CONFIRMED`, `CANCELLED` |
| `CONFIRMED` | `COMPLETED`, `CANCELLED` |

Terminal: `CANCELLED`, `COMPLETED`.

A booking can be created from an enquiry only when the enquiry is `CONTACTED`, `QUOTATION_SENT`, or `CONFIRMED`.

### Payment

| From | Allowed to |
| --- | --- |
| `SUCCESS` | `REFUNDED` |
| `FAILED` | none |
| `REFUNDED` | none |

Same-status updates are treated as no-ops. New payments cannot be created as `REFUNDED`. A `SUCCESS` payment cannot exceed the booking remaining balance, and payments cannot be recorded against a `CANCELLED` booking.

### Expense

| From | Allowed to |
| --- | --- |
| `PENDING` | `PAID`, `CANCELLED` |
| `PAID` | `CANCELLED` |

Terminal: `CANCELLED`.

### Invoice

- `DRAFT` can be issued.
- `DRAFT` can be updated.
- Cancellation is rejected for `PAID` and `PARTIALLY_PAID`, and when payments exist.
- Payment status is synchronized from successful payments.
- `OVERDUE` is derived when the due date has passed and the invoice is not fully paid.

### Inventory allocation

- Outstanding quantity `<= 0` sets `RETURNED` and records `returnedAt`.
- Any processed return/damage/loss leaves a positive outstanding quantity in `PARTIALLY_RETURNED`.
- Damaged units reduce allocated quantity, increase damaged quantity, and set the item condition to `DAMAGED`.

## Pagination

Only these endpoints return Spring `Page<T>`:

- `GET /api/v1/invoices`
- `GET /api/v1/invoices/customer/{customerId}`
- `GET /api/v1/invoices/status/{status}`
- `GET /api/v1/invoices/date-range`

Gallery endpoints accept `page` and `size` but return a bare array. All other list endpoints return a bare array with no pagination.
