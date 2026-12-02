package com.vivektenthouse.vivektenthousebackend.invoice.service;

import com.vivektenthouse.vivektenthousebackend.booking.entity.Booking;
import com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService;
import com.vivektenthouse.vivektenthousebackend.booking.entity.BookingStatus;
import com.vivektenthouse.vivektenthousebackend.booking.repository.BookingRepository;
import com.vivektenthouse.vivektenthousebackend.customer.entity.Customer;
import com.vivektenthouse.vivektenthousebackend.customer.repository.CustomerRepository;
import com.vivektenthouse.vivektenthousebackend.invoice.dto.InvoiceFromBookingRequest;
import com.vivektenthouse.vivektenthousebackend.invoice.dto.InvoiceItemRequest;
import com.vivektenthouse.vivektenthousebackend.invoice.dto.InvoiceItemResponse;
import com.vivektenthouse.vivektenthousebackend.invoice.dto.InvoiceRequest;
import com.vivektenthouse.vivektenthousebackend.invoice.dto.InvoiceResponse;
import com.vivektenthouse.vivektenthousebackend.invoice.dto.InvoiceSummaryResponse;
import com.vivektenthouse.vivektenthousebackend.invoice.entity.Invoice;
import com.vivektenthouse.vivektenthousebackend.invoice.entity.InvoiceItem;
import com.vivektenthouse.vivektenthousebackend.invoice.entity.InvoiceStatus;
import com.vivektenthouse.vivektenthousebackend.invoice.exception.DuplicateInvoiceException;
import com.vivektenthouse.vivektenthousebackend.invoice.exception.InvalidInvoiceRequestException;
import com.vivektenthouse.vivektenthousebackend.invoice.exception.InvalidInvoiceStatusTransitionException;
import com.vivektenthouse.vivektenthousebackend.invoice.exception.InvoiceConflictException;
import com.vivektenthouse.vivektenthousebackend.invoice.repository.InvoiceRepository;
import com.vivektenthouse.vivektenthousebackend.invoice.util.InvoiceNumberGenerator;
import com.vivektenthouse.vivektenthousebackend.invoice.util.InvoicePdfGenerator;
import com.vivektenthouse.vivektenthousebackend.invoice.util.InvoicePdfResult;
import com.vivektenthouse.vivektenthousebackend.payment.enums.PaymentStatus;
import com.vivektenthouse.vivektenthousebackend.payment.repository.PaymentRepository;
import com.vivektenthouse.vivektenthousebackend.servicecatalog.entity.Service;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class InvoiceService {

    private static final int MONEY_SCALE = 2;
    private static final int DESCRIPTION_MAX_LENGTH = 255;

    private static final Set<InvoiceStatus> OUTSTANDING_STATUSES = Set.of(
            InvoiceStatus.ISSUED,
            InvoiceStatus.PARTIALLY_PAID,
            InvoiceStatus.OVERDUE
    );

    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final InvoiceNumberGenerator invoiceNumberGenerator;
    private final InvoicePdfGenerator invoicePdfGenerator;

    public InvoiceService(InvoiceRepository invoiceRepository,
                          CustomerRepository customerRepository,
                          BookingRepository bookingRepository,
                          PaymentRepository paymentRepository,
                          InvoiceNumberGenerator invoiceNumberGenerator,
                          InvoicePdfGenerator invoicePdfGenerator) {
        this.invoiceRepository = invoiceRepository;
        this.customerRepository = customerRepository;
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
        this.invoiceNumberGenerator = invoiceNumberGenerator;
        this.invoicePdfGenerator = invoicePdfGenerator;
    }

    @Transactional
    public InvoiceResponse createInvoice(InvoiceRequest request) {
        if (request == null) {
            throw new InvalidInvoiceRequestException("Invoice request is required");
        }

        Customer customer = resolveCustomer(request.getCustomerId());
        Booking booking = resolveBooking(request.getBookingId());
        validateBookingBelongsToCustomer(booking, customer);
        ensureBookingCanBeInvoiced(booking);
        ensureNoDuplicateInvoice(booking.getId(), null);

        LocalDate invoiceDate = requireInvoiceDate(request.getInvoiceDate());
        LocalDate dueDate = validateDueDate(invoiceDate, request.getDueDate());
        List<InvoiceItem> items = buildItemsFromRequest(request.getItems());

        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(invoiceNumberGenerator.generate(invoiceDate));
        invoice.setCustomer(customer);
        invoice.setBooking(booking);
        invoice.setInvoiceDate(invoiceDate);
        invoice.setDueDate(dueDate);
        invoice.setStatus(InvoiceStatus.DRAFT);
        invoice.setNotes(trimToNull(request.getNotes()));
        attachItems(invoice, items);
        applyInvoiceAmounts(invoice, items, request.getDiscountAmount(), request.getTaxAmount());

        Invoice savedInvoice = invoiceRepository.saveAndFlush(invoice);
        return toResponse(savedInvoice);
    }

    @Transactional
    public InvoiceResponse generateInvoiceFromBooking(Long bookingId, InvoiceFromBookingRequest request) {
        Booking booking = resolveBooking(bookingId);
        ensureBookingCanBeInvoiced(booking);
        ensureNoDuplicateInvoice(booking.getId(), null);

        LocalDate invoiceDate = request != null && request.getInvoiceDate() != null
                ? request.getInvoiceDate()
                : LocalDate.now();
        LocalDate dueDate = validateDueDate(invoiceDate, request == null ? null : request.getDueDate());
        List<InvoiceItem> items = buildItemsFromBooking(booking);

        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(invoiceNumberGenerator.generate(invoiceDate));
        invoice.setCustomer(booking.getCustomer());
        invoice.setBooking(booking);
        invoice.setInvoiceDate(invoiceDate);
        invoice.setDueDate(dueDate);
        invoice.setStatus(InvoiceStatus.DRAFT);
        invoice.setNotes(resolveNotes(request, booking));
        attachItems(invoice, items);
        applyInvoiceAmounts(
                invoice,
                items,
                request == null ? null : request.getDiscountAmount(),
                request == null ? null : request.getTaxAmount()
        );

        Invoice savedInvoice = invoiceRepository.saveAndFlush(invoice);
        return toResponse(savedInvoice);
    }

    public Page<InvoiceResponse> getAllInvoices(Pageable pageable) {
        return invoiceRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional
    public InvoiceResponse getInvoiceById(Long id) {
        Invoice invoice = findInvoice(id);
        synchronizePayments(invoice, false);
        return toResponse(invoice);
    }

    @Transactional
    public InvoiceResponse getInvoiceByNumber(String invoiceNumber) {
        Invoice invoice = invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Invoice not found with number: " + invoiceNumber));
        synchronizePayments(invoice, false);
        return toResponse(invoice);
    }

    public Page<InvoiceResponse> getInvoicesByCustomer(Long customerId, Pageable pageable) {
        ensureCustomerExists(customerId);
        return invoiceRepository.findByCustomerId(customerId, pageable).map(this::toResponse);
    }

    @Transactional
    public InvoiceResponse getInvoiceByBooking(Long bookingId) {
        Invoice invoice = invoiceRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Invoice not found for booking id: " + bookingId));
        synchronizePayments(invoice, false);
        return toResponse(invoice);
    }

    @Transactional
    public InvoiceResponse updateInvoice(Long id, InvoiceRequest request) {
        if (request == null) {
            throw new InvalidInvoiceRequestException("Invoice request is required");
        }

        Invoice invoice = findInvoice(id);
        if (invoice.getStatus() != InvoiceStatus.DRAFT) {
            throw new InvoiceConflictException(
                    "Only draft invoices can be updated; current status is " + invoice.getStatus());
        }

        Customer customer = resolveCustomer(request.getCustomerId());
        Booking booking = resolveBooking(request.getBookingId());
        validateBookingBelongsToCustomer(booking, customer);
        ensureBookingCanBeInvoiced(booking);
        ensureNoDuplicateInvoice(booking.getId(), invoice.getId());

        LocalDate invoiceDate = requireInvoiceDate(request.getInvoiceDate());
        LocalDate dueDate = validateDueDate(invoiceDate, request.getDueDate());
        List<InvoiceItem> items = buildItemsFromRequest(request.getItems());

        invoice.setCustomer(customer);
        invoice.setBooking(booking);
        invoice.setInvoiceDate(invoiceDate);
        invoice.setDueDate(dueDate);
        invoice.setNotes(trimToNull(request.getNotes()));
        invoice.clearItems();
        attachItems(invoice, items);
        applyInvoiceAmounts(invoice, items, request.getDiscountAmount(), request.getTaxAmount());

        Invoice updatedInvoice = invoiceRepository.saveAndFlush(invoice);
        return toResponse(updatedInvoice);
    }

    @Transactional
    public InvoiceResponse issueInvoice(Long id) {
        Invoice invoice = findInvoice(id);
        if (invoice.getStatus() != InvoiceStatus.DRAFT) {
            throw new InvalidInvoiceStatusTransitionException(
                    "Only draft invoices can be issued; current status is " + invoice.getStatus());
        }

        synchronizePayments(invoice, true);
        invoice.setStatus(resolveStatusForPayments(invoice));

        Invoice updatedInvoice = invoiceRepository.saveAndFlush(invoice);
        return toResponse(updatedInvoice);
    }

    @Transactional
    public InvoiceResponse cancelInvoice(Long id) {
        Invoice invoice = findInvoice(id);
        if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
            return toResponse(invoice);
        }

        if (invoice.getStatus() == InvoiceStatus.PAID
                || invoice.getStatus() == InvoiceStatus.PARTIALLY_PAID) {
            throw new InvalidInvoiceStatusTransitionException(
                    "Cannot cancel an invoice in status " + invoice.getStatus()
                            + "; refund recorded payments before cancelling");
        }

        BigDecimal paidAmount = calculatePaymentsForBooking(invoice.getBooking().getId());
        if (paidAmount.compareTo(BigDecimal.ZERO) > 0) {
            throw new InvoiceConflictException(
                    "Cannot cancel an invoice with recorded payments; refund payments before cancelling");
        }

        if (invoice.getStatus() != InvoiceStatus.DRAFT
                && invoice.getStatus() != InvoiceStatus.ISSUED
                && invoice.getStatus() != InvoiceStatus.OVERDUE) {
            throw new InvalidInvoiceStatusTransitionException(
                    "Invalid invoice status transition from " + invoice.getStatus()
                            + " to " + InvoiceStatus.CANCELLED);
        }

        invoice.setStatus(InvoiceStatus.CANCELLED);
        invoice.setAmountPaid(zeroMoney());
        invoice.setBalanceDue(normalizeMoney(invoice.getTotalAmount()));

        Invoice updatedInvoice = invoiceRepository.saveAndFlush(invoice);
        return toResponse(updatedInvoice);
    }

    @Transactional
    public InvoiceResponse updateInvoicePaymentStatus(Long id) {
        Invoice invoice = findInvoice(id);
        if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
            throw new InvoiceConflictException("Cannot synchronize payments for a cancelled invoice");
        }

        synchronizePayments(invoice, true);
        if (invoice.getStatus() != InvoiceStatus.DRAFT) {
            invoice.setStatus(resolveStatusForPayments(invoice));
        }

        Invoice updatedInvoice = invoiceRepository.saveAndFlush(invoice);
        return toResponse(updatedInvoice);
    }

    @Transactional
    public List<InvoiceResponse> getOutstandingInvoices() {
        synchronizeAllInvoicePayments();
        return invoiceRepository
                .findByStatusInAndBalanceDueGreaterThanOrderByDueDateAscIdAsc(
                        OUTSTANDING_STATUSES,
                        zeroMoney()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public InvoiceSummaryResponse getInvoiceSummary() {
        synchronizeAllInvoicePayments();

        long draftCount = 0L;
        long issuedCount = 0L;
        long partiallyPaidCount = 0L;
        long paidCount = 0L;
        long overdueCount = 0L;
        long cancelledCount = 0L;

        for (Object[] row : invoiceRepository.countByStatusGrouped()) {
            InvoiceStatus status = (InvoiceStatus) row[0];
            long count = ((Number) row[1]).longValue();
            if (status == null) {
                continue;
            }
            switch (status) {
                case DRAFT -> draftCount = count;
                case ISSUED -> issuedCount = count;
                case PARTIALLY_PAID -> partiallyPaidCount = count;
                case PAID -> paidCount = count;
                case OVERDUE -> overdueCount = count;
                case CANCELLED -> cancelledCount = count;
            }
        }

        long totalInvoices = draftCount + issuedCount + partiallyPaidCount
                + paidCount + overdueCount + cancelledCount;
        long outstandingInvoiceCount = invoiceRepository.countOutstanding(OUTSTANDING_STATUSES);

        BigDecimal totalInvoicedAmount = nullSafeMoney(
                invoiceRepository.sumTotalAmountExcludingStatus(InvoiceStatus.CANCELLED));
        BigDecimal totalPaidAmount = nullSafeMoney(
                invoiceRepository.sumAmountPaidExcludingStatus(InvoiceStatus.CANCELLED));
        BigDecimal totalOutstandingAmount = nullSafeMoney(
                invoiceRepository.sumOutstandingBalance(OUTSTANDING_STATUSES));

        return new InvoiceSummaryResponse(
                totalInvoices,
                draftCount,
                issuedCount,
                partiallyPaidCount,
                paidCount,
                overdueCount,
                cancelledCount,
                outstandingInvoiceCount,
                totalInvoicedAmount,
                totalPaidAmount,
                totalOutstandingAmount
        );
    }

    public Page<InvoiceResponse> getInvoicesByStatus(InvoiceStatus status, Pageable pageable) {
        if (status == null) {
            throw new InvalidInvoiceRequestException("Invoice status is required");
        }
        return invoiceRepository.findByStatus(status, pageable).map(this::toResponse);
    }

    public Page<InvoiceResponse> getInvoicesByDateRange(LocalDate startDate, LocalDate endDate,
                                                        Pageable pageable) {
        if (startDate == null || endDate == null) {
            throw new InvalidInvoiceRequestException("startDate and endDate are required");
        }
        if (startDate.isAfter(endDate)) {
            throw new InvalidInvoiceRequestException("startDate must not be after endDate");
        }
        return invoiceRepository.findByInvoiceDateBetween(startDate, endDate, pageable)
                .map(this::toResponse);
    }

    public InvoicePdfResult generateInvoicePdf(Long id) {
        Invoice invoice = findInvoice(id);
        byte[] pdfContent = invoicePdfGenerator.generate(toResponse(invoice));
        String fileName = "invoice-" + invoice.getInvoiceNumber() + ".pdf";
        return new InvoicePdfResult(fileName, pdfContent);
    }

    private Invoice findInvoice(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Invoice not found with id: " + id));
    }

    private Customer resolveCustomer(Long customerId) {
        if (customerId == null) {
            throw new InvalidInvoiceRequestException("customerId is required");
        }
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Customer not found with id: " + customerId));
    }

    private Booking resolveBooking(Long bookingId) {
        if (bookingId == null) {
            throw new InvalidInvoiceRequestException("bookingId is required");
        }
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Booking not found with id: " + bookingId));
    }

    private void ensureCustomerExists(Long customerId) {
        if (customerId == null) {
            throw new InvalidInvoiceRequestException("customerId is required");
        }
        if (!customerRepository.existsById(customerId)) {
            throw new EntityNotFoundException("Customer not found with id: " + customerId);
        }
    }

    private void validateBookingBelongsToCustomer(Booking booking, Customer customer) {
        if (booking.getCustomer() == null
                || !booking.getCustomer().getId().equals(customer.getId())) {
            throw new InvalidInvoiceRequestException(
                    "Booking " + booking.getId() + " does not belong to customer " + customer.getId());
        }
    }

    private void ensureBookingCanBeInvoiced(Booking booking) {
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new InvoiceConflictException(
                    "Cannot create an invoice for cancelled booking id: " + booking.getId());
        }
    }

    private void ensureNoDuplicateInvoice(Long bookingId, Long excludedInvoiceId) {
        boolean duplicate = excludedInvoiceId == null
                ? invoiceRepository.existsByBookingId(bookingId)
                : invoiceRepository.existsByBookingIdAndIdNot(bookingId, excludedInvoiceId);
        if (duplicate) {
            throw new DuplicateInvoiceException(
                    "An invoice already exists for booking id: " + bookingId);
        }
    }

    private LocalDate requireInvoiceDate(LocalDate invoiceDate) {
        if (invoiceDate == null) {
            throw new InvalidInvoiceRequestException("invoiceDate is required");
        }
        return invoiceDate;
    }

    private LocalDate validateDueDate(LocalDate invoiceDate, LocalDate dueDate) {
        if (dueDate != null && dueDate.isBefore(invoiceDate)) {
            throw new InvalidInvoiceRequestException("dueDate must not be before invoiceDate");
        }
        return dueDate;
    }

    private List<InvoiceItem> buildItemsFromRequest(List<InvoiceItemRequest> itemRequests) {
        if (itemRequests == null || itemRequests.isEmpty()) {
            throw new InvalidInvoiceRequestException("At least one invoice item is required");
        }

        List<InvoiceItem> items = new ArrayList<>();
        for (InvoiceItemRequest itemRequest : itemRequests) {
            if (itemRequest == null) {
                throw new InvalidInvoiceRequestException("Invoice item must not be null");
            }

            String description = trimToNull(itemRequest.getDescription());
            if (description == null) {
                throw new InvalidInvoiceRequestException("Item description is required");
            }
            if (description.length() > DESCRIPTION_MAX_LENGTH) {
                throw new InvalidInvoiceRequestException(
                        "Item description must not exceed " + DESCRIPTION_MAX_LENGTH + " characters");
            }

            Integer quantity = itemRequest.getQuantity();
            if (quantity == null || quantity < 1) {
                throw new InvalidInvoiceRequestException("Item quantity must be at least 1");
            }

            BigDecimal unitPrice = normalizeNonNegative(itemRequest.getUnitPrice(), "Item unit price");
            BigDecimal lineTotal = normalizeMoney(unitPrice.multiply(BigDecimal.valueOf(quantity)));

            InvoiceItem item = new InvoiceItem();
            item.setDescription(description);
            item.setQuantity(quantity);
            item.setUnitPrice(unitPrice);
            item.setLineTotal(lineTotal);
            items.add(item);
        }
        return items;
    }

    private List<InvoiceItem> buildItemsFromBooking(Booking booking) {
        List<BookingService> bookingServices = booking.getBookingServices();
        if (bookingServices == null || bookingServices.isEmpty()) {
            throw new InvalidInvoiceRequestException(
                    "Booking " + booking.getId() + " does not contain any services to invoice");
        }

        List<InvoiceItem> items = new ArrayList<>();
        for (BookingService bookingService : bookingServices) {
            Service service = bookingService.getService();
            if (service == null) {
                throw new InvalidInvoiceRequestException(
                        "Booking service is not linked to a service catalog entry");
            }

            String description = service.getName();
            if (service.getCategory() != null && !service.getCategory().isBlank()) {
                description = description + " - " + service.getCategory();
            }
            description = limitDescription(description);

            Integer quantity = bookingService.getQuantity();
            if (quantity == null || quantity < 1) {
                throw new InvalidInvoiceRequestException(
                        "Booking service quantity must be at least 1");
            }

            BigDecimal unitPrice = normalizeNonNegative(
                    bookingService.getAgreedPrice(), "Booking service agreed price");
            BigDecimal lineTotal = normalizeMoney(unitPrice.multiply(BigDecimal.valueOf(quantity)));

            InvoiceItem item = new InvoiceItem();
            item.setDescription(description);
            item.setQuantity(quantity);
            item.setUnitPrice(unitPrice);
            item.setLineTotal(lineTotal);
            items.add(item);
        }
        return items;
    }

    private void attachItems(Invoice invoice, List<InvoiceItem> items) {
        for (InvoiceItem item : items) {
            invoice.addItem(item);
        }
    }

    private void applyInvoiceAmounts(Invoice invoice, List<InvoiceItem> items,
                                     BigDecimal discountInput, BigDecimal taxInput) {
        BigDecimal subtotal = calculateSubtotal(items);
        BigDecimal discountAmount = normalizeNonNegative(discountInput, "Discount amount");
        if (discountAmount.compareTo(subtotal) > 0) {
            throw new InvalidInvoiceRequestException("Discount amount cannot exceed the subtotal");
        }

        BigDecimal taxAmount = normalizeNonNegative(taxInput, "Tax amount");
        BigDecimal totalAmount = normalizeMoney(subtotal.subtract(discountAmount).add(taxAmount));
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidInvoiceRequestException("Invoice total must not be negative");
        }

        BigDecimal amountPaid = calculatePaymentsForBooking(invoice.getBooking().getId());
        if (amountPaid.compareTo(totalAmount) > 0) {
            throw new InvoiceConflictException(
                    "Payments already recorded for booking " + invoice.getBooking().getId()
                            + " (" + amountPaid.toPlainString()
                            + ") exceed the invoice total (" + totalAmount.toPlainString() + ")");
        }

        invoice.setSubtotal(subtotal);
        invoice.setDiscountAmount(discountAmount);
        invoice.setTaxAmount(taxAmount);
        invoice.setTotalAmount(totalAmount);
        invoice.setAmountPaid(amountPaid);
        invoice.setBalanceDue(normalizeMoney(totalAmount.subtract(amountPaid)));
    }

    private BigDecimal calculateSubtotal(List<InvoiceItem> items) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (InvoiceItem item : items) {
            subtotal = subtotal.add(item.getLineTotal());
        }
        return normalizeMoney(subtotal);
    }

    private BigDecimal calculatePaymentsForBooking(Long bookingId) {
        BigDecimal successfulPayments = paymentRepository
                .sumAmountByBookingIdAndPaymentStatus(bookingId, PaymentStatus.SUCCESS);
        return successfulPayments == null ? zeroMoney() : normalizeMoney(successfulPayments);
    }

    private void synchronizeAllInvoicePayments() {
        for (Invoice invoice : invoiceRepository.findByStatusNot(InvoiceStatus.CANCELLED)) {
            synchronizePayments(invoice, false);
        }
    }

    private void synchronizePayments(Invoice invoice, boolean enforceTotal) {
        if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
            return;
        }

        BigDecimal totalAmount = normalizeMoney(invoice.getTotalAmount());
        BigDecimal amountPaid = calculatePaymentsForBooking(invoice.getBooking().getId());

        if (amountPaid.compareTo(totalAmount) > 0) {
            if (enforceTotal) {
                throw new InvoiceConflictException(
                        "Payments recorded for booking " + invoice.getBooking().getId()
                                + " (" + amountPaid.toPlainString()
                                + ") exceed the invoice total (" + totalAmount.toPlainString() + ")");
            }
            amountPaid = totalAmount;
        }

        invoice.setAmountPaid(amountPaid);
        invoice.setBalanceDue(normalizeMoney(totalAmount.subtract(amountPaid)));

        if (invoice.getStatus() != InvoiceStatus.DRAFT) {
            invoice.setStatus(resolveStatusForPayments(invoice));
        }
    }

    private InvoiceStatus resolveStatusForPayments(Invoice invoice) {
        BigDecimal totalAmount = normalizeMoney(invoice.getTotalAmount());
        BigDecimal amountPaid = normalizeMoney(invoice.getAmountPaid());

        if (amountPaid.compareTo(totalAmount) >= 0) {
            return InvoiceStatus.PAID;
        }

        boolean overdue = invoice.getDueDate() != null
                && invoice.getDueDate().isBefore(LocalDate.now());

        if (amountPaid.compareTo(BigDecimal.ZERO) > 0) {
            return overdue ? InvoiceStatus.OVERDUE : InvoiceStatus.PARTIALLY_PAID;
        }

        return overdue ? InvoiceStatus.OVERDUE : InvoiceStatus.ISSUED;
    }

    private BigDecimal normalizeNonNegative(BigDecimal amount, String fieldName) {
        if (amount == null) {
            return zeroMoney();
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidInvoiceRequestException(fieldName + " must not be negative");
        }
        return normalizeMoney(amount);
    }

    private BigDecimal normalizeMoney(BigDecimal amount) {
        return amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal zeroMoney() {
        return BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal nullSafeMoney(BigDecimal amount) {
        return amount == null ? zeroMoney() : normalizeMoney(amount);
    }

    private String limitDescription(String description) {
        String value = trimToNull(description);
        if (value == null) {
            throw new InvalidInvoiceRequestException("Service description is required");
        }
        return value.length() > DESCRIPTION_MAX_LENGTH
                ? value.substring(0, DESCRIPTION_MAX_LENGTH)
                : value;
    }

    private String resolveNotes(InvoiceFromBookingRequest request, Booking booking) {
        String requestNotes = request == null ? null : trimToNull(request.getNotes());
        return requestNotes != null ? requestNotes : trimToNull(booking.getNotes());
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private InvoiceResponse toResponse(Invoice invoice) {
        Customer customer = invoice.getCustomer();
        Booking booking = invoice.getBooking();

        List<InvoiceItemResponse> items = invoice.getItems()
                .stream()
                .map(this::toItemResponse)
                .toList();

        return new InvoiceResponse(
                invoice.getId(),
                invoice.getInvoiceNumber(),
                customer == null ? null : customer.getId(),
                customer == null ? null : customer.getName(),
                customer == null ? null : customer.getPhone(),
                customer == null ? null : customer.getEmail(),
                customer == null ? null : customer.getAddress(),
                booking == null ? null : booking.getId(),
                booking == null ? null : booking.getBookingNumber(),
                booking == null ? null : booking.getEventType(),
                booking == null ? null : booking.getEventDate(),
                booking == null ? null : booking.getEventLocation(),
                invoice.getInvoiceDate(),
                invoice.getDueDate(),
                invoice.getSubtotal(),
                invoice.getDiscountAmount(),
                invoice.getTaxAmount(),
                invoice.getTotalAmount(),
                invoice.getAmountPaid(),
                invoice.getBalanceDue(),
                invoice.getStatus(),
                invoice.getNotes(),
                items,
                invoice.getCreatedAt(),
                invoice.getUpdatedAt()
        );
    }

    private InvoiceItemResponse toItemResponse(InvoiceItem item) {
        return new InvoiceItemResponse(
                item.getId(),
                item.getDescription(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getLineTotal()
        );
    }
}
