package com.vivektenthouse.vivektenthousebackend.expense.service;

import com.vivektenthouse.vivektenthousebackend.booking.entity.Booking;
import com.vivektenthouse.vivektenthousebackend.booking.repository.BookingRepository;
import com.vivektenthouse.vivektenthousebackend.expense.dto.ExpenseCategorySummary;
import com.vivektenthouse.vivektenthousebackend.expense.dto.ExpenseDailySummaryResponse;
import com.vivektenthouse.vivektenthousebackend.expense.dto.ExpenseMonthlySummaryResponse;
import com.vivektenthouse.vivektenthousebackend.expense.dto.ExpenseRequest;
import com.vivektenthouse.vivektenthousebackend.expense.dto.ExpenseResponse;
import com.vivektenthouse.vivektenthousebackend.expense.dto.ExpenseSummaryResponse;
import com.vivektenthouse.vivektenthousebackend.expense.dto.ExpenseUpdateRequest;
import com.vivektenthouse.vivektenthousebackend.expense.dto.ExpenseYearlySummaryResponse;
import com.vivektenthouse.vivektenthousebackend.expense.entity.Expense;
import com.vivektenthouse.vivektenthousebackend.expense.enums.ExpenseCategory;
import com.vivektenthouse.vivektenthousebackend.expense.enums.ExpenseStatus;
import com.vivektenthouse.vivektenthousebackend.expense.enums.PaymentMethod;
import com.vivektenthouse.vivektenthousebackend.expense.exception.ExpenseConflictException;
import com.vivektenthouse.vivektenthousebackend.expense.exception.InvalidExpenseRequestException;
import com.vivektenthouse.vivektenthousebackend.expense.exception.InvalidExpenseStatusTransitionException;
import com.vivektenthouse.vivektenthousebackend.expense.repository.ExpenseRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ExpenseService {

    private static final int MONEY_SCALE = 2;
    private static final int TITLE_MAX_LENGTH = 150;

    private static final Map<ExpenseStatus, Set<ExpenseStatus>> ALLOWED_STATUS_TRANSITIONS = Map.of(
            ExpenseStatus.PENDING, EnumSet.of(ExpenseStatus.PAID, ExpenseStatus.CANCELLED),
            ExpenseStatus.PAID, EnumSet.of(ExpenseStatus.CANCELLED),
            ExpenseStatus.CANCELLED, EnumSet.noneOf(ExpenseStatus.class)
    );

    private final ExpenseRepository expenseRepository;
    private final BookingRepository bookingRepository;

    public ExpenseService(ExpenseRepository expenseRepository, BookingRepository bookingRepository) {
        this.expenseRepository = expenseRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public ExpenseResponse createExpense(ExpenseRequest request) {
        Expense expense = new Expense();
        applyFields(
                expense,
                request.getTitle(),
                request.getDescription(),
                request.getCategory(),
                request.getAmount(),
                request.getExpenseDate(),
                request.getPaymentMethod(),
                request.getReceiptUrl(),
                request.getBookingId(),
                request.getNotes()
        );
        expense.setPaymentStatus(request.getPaymentStatus() == null
                ? ExpenseStatus.PENDING
                : request.getPaymentStatus());

        Expense savedExpense = expenseRepository.saveAndFlush(expense);
        return toResponse(savedExpense);
    }

    public List<ExpenseResponse> getAllExpenses() {
        return expenseRepository.findAllByOrderByExpenseDateDescIdDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    public ExpenseResponse getExpenseById(Long id) {
        return toResponse(findExpense(id));
    }

    @Transactional
    public ExpenseResponse updateExpense(Long id, ExpenseUpdateRequest request) {
        Expense expense = findExpense(id);
        if (expense.getPaymentStatus() == ExpenseStatus.CANCELLED) {
            throw new ExpenseConflictException("Cannot update a cancelled expense");
        }

        applyFields(
                expense,
                request.getTitle(),
                request.getDescription(),
                request.getCategory(),
                request.getAmount(),
                request.getExpenseDate(),
                request.getPaymentMethod(),
                request.getReceiptUrl(),
                request.getBookingId(),
                request.getNotes()
        );

        Expense updatedExpense = expenseRepository.saveAndFlush(expense);
        return toResponse(updatedExpense);
    }

    @Transactional
    public void deleteExpense(Long id) {
        Expense expense = findExpense(id);
        if (expense.getPaymentStatus() != ExpenseStatus.CANCELLED) {
            throw new ExpenseConflictException(
                    "Only cancelled expenses can be deleted; cancel the expense first");
        }
        expenseRepository.delete(expense);
        expenseRepository.flush();
    }

    public List<ExpenseResponse> getExpensesByCategory(ExpenseCategory category) {
        if (category == null) {
            throw new InvalidExpenseRequestException("category must not be null");
        }
        return expenseRepository.findByCategoryOrderByExpenseDateDescIdDesc(category).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ExpenseResponse> getExpensesByStatus(ExpenseStatus paymentStatus) {
        if (paymentStatus == null) {
            throw new InvalidExpenseRequestException("paymentStatus must not be null");
        }
        return expenseRepository.findByPaymentStatusOrderByExpenseDateDescIdDesc(paymentStatus).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ExpenseResponse> getExpensesByPaymentMethod(PaymentMethod paymentMethod) {
        if (paymentMethod == null) {
            throw new InvalidExpenseRequestException("paymentMethod must not be null");
        }
        return expenseRepository.findByPaymentMethodOrderByExpenseDateDescIdDesc(paymentMethod).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ExpenseResponse> getExpensesByDateRange(LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        return expenseRepository.findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(startDate, endDate)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ExpenseResponse> getExpensesByBooking(Long bookingId) {
        ensureBookingExists(bookingId);
        return expenseRepository.findByBookingIdOrderByExpenseDateDescIdDesc(bookingId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ExpenseResponse updateExpenseStatus(Long id, ExpenseStatus newStatus) {
        if (newStatus == null) {
            throw new InvalidExpenseRequestException("status must not be null");
        }

        Expense expense = findExpense(id);
        ExpenseStatus currentStatus = expense.getPaymentStatus();

        if (currentStatus == newStatus) {
            return toResponse(expense);
        }

        Set<ExpenseStatus> allowedStatuses = ALLOWED_STATUS_TRANSITIONS.get(currentStatus);
        if (allowedStatuses == null || !allowedStatuses.contains(newStatus)) {
            throw new InvalidExpenseStatusTransitionException(
                    "Invalid expense status transition from " + currentStatus + " to " + newStatus);
        }

        expense.setPaymentStatus(newStatus);
        Expense updatedExpense = expenseRepository.saveAndFlush(expense);
        return toResponse(updatedExpense);
    }

    public List<ExpenseDailySummaryResponse> getDailyExpenseSummary() {
        return expenseRepository.aggregateDaily(
                        ExpenseStatus.PAID,
                        ExpenseStatus.PENDING,
                        ExpenseStatus.CANCELLED)
                .stream()
                .map(this::toDailySummary)
                .toList();
    }

    public List<ExpenseMonthlySummaryResponse> getMonthlyExpenseSummary() {
        return expenseRepository.aggregateMonthly(
                        ExpenseStatus.PAID,
                        ExpenseStatus.PENDING,
                        ExpenseStatus.CANCELLED)
                .stream()
                .map(this::toMonthlySummary)
                .toList();
    }

    public List<ExpenseYearlySummaryResponse> getYearlyExpenseSummary() {
        return expenseRepository.aggregateYearly(
                        ExpenseStatus.PAID,
                        ExpenseStatus.PENDING,
                        ExpenseStatus.CANCELLED)
                .stream()
                .map(this::toYearlySummary)
                .toList();
    }

    public ExpenseSummaryResponse getExpenseSummary() {
        BigDecimal paidAmount = zeroMoney();
        BigDecimal pendingAmount = zeroMoney();
        long paidCount = 0L;
        long pendingCount = 0L;
        long cancelledCount = 0L;

        for (Object[] row : expenseRepository.aggregateByStatus()) {
            ExpenseStatus status = (ExpenseStatus) row[0];
            if (status == null) {
                continue;
            }
            BigDecimal amount = toMoney(row[1]);
            long count = toLong(row[2]);
            switch (status) {
                case PAID -> {
                    paidAmount = amount;
                    paidCount = count;
                }
                case PENDING -> {
                    pendingAmount = amount;
                    pendingCount = count;
                }
                case CANCELLED -> cancelledCount = count;
            }
        }

        List<ExpenseCategorySummary> categoryBreakdown = expenseRepository.aggregateByCategory(
                        ExpenseStatus.PAID,
                        ExpenseStatus.PENDING,
                        ExpenseStatus.CANCELLED)
                .stream()
                .map(this::toCategorySummary)
                .toList();

        return new ExpenseSummaryResponse(
                normalizeMoney(paidAmount.add(pendingAmount)),
                paidAmount,
                pendingAmount,
                paidCount + pendingCount,
                paidCount,
                pendingCount,
                cancelledCount,
                categoryBreakdown
        );
    }

    private Expense findExpense(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Expense not found with id: " + id));
    }

    private void ensureBookingExists(Long bookingId) {
        if (bookingId == null) {
            throw new InvalidExpenseRequestException("bookingId must not be null");
        }
        if (!bookingRepository.existsById(bookingId)) {
            throw new EntityNotFoundException("Booking not found with id: " + bookingId);
        }
    }

    private Booking resolveBooking(Long bookingId) {
        if (bookingId == null) {
            return null;
        }
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with id: " + bookingId));
    }

    private void applyFields(Expense expense,
                             String title,
                             String description,
                             ExpenseCategory category,
                             BigDecimal amount,
                             LocalDate expenseDate,
                             PaymentMethod paymentMethod,
                             String receiptUrl,
                             Long bookingId,
                             String notes) {
        expense.setTitle(requireTitle(title));
        expense.setDescription(trimToNull(description));
        expense.setCategory(requireCategory(category));
        expense.setAmount(requirePositiveAmount(amount));
        expense.setExpenseDate(requireExpenseDate(expenseDate));
        expense.setPaymentMethod(paymentMethod);
        expense.setReceiptUrl(ReceiptUrlValidator.normalizeAndValidate(receiptUrl));
        expense.setBooking(resolveBooking(bookingId));
        expense.setNotes(trimToNull(notes));
    }

    private String requireTitle(String title) {
        String normalizedTitle = trimToNull(title);
        if (normalizedTitle == null) {
            throw new InvalidExpenseRequestException("title is required");
        }
        if (normalizedTitle.length() > TITLE_MAX_LENGTH) {
            throw new InvalidExpenseRequestException(
                    "title must not exceed " + TITLE_MAX_LENGTH + " characters");
        }
        return normalizedTitle;
    }

    private ExpenseCategory requireCategory(ExpenseCategory category) {
        if (category == null) {
            throw new InvalidExpenseRequestException("category is required");
        }
        return category;
    }

    private BigDecimal requirePositiveAmount(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidExpenseRequestException("amount is required");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidExpenseRequestException("amount must be greater than zero");
        }
        return normalizeMoney(amount);
    }

    private LocalDate requireExpenseDate(LocalDate expenseDate) {
        if (expenseDate == null) {
            throw new InvalidExpenseRequestException("expenseDate is required");
        }
        return expenseDate;
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new InvalidExpenseRequestException("startDate and endDate are required");
        }
        if (startDate.isAfter(endDate)) {
            throw new InvalidExpenseRequestException("startDate must not be after endDate");
        }
    }

    private ExpenseDailySummaryResponse toDailySummary(Object[] row) {
        BigDecimal paidAmount = toMoney(row[1]);
        BigDecimal pendingAmount = toMoney(row[2]);
        return new ExpenseDailySummaryResponse(
                toLocalDate(row[0]),
                normalizeMoney(paidAmount.add(pendingAmount)),
                paidAmount,
                pendingAmount,
                toLong(row[3])
        );
    }

    private ExpenseMonthlySummaryResponse toMonthlySummary(Object[] row) {
        BigDecimal paidAmount = toMoney(row[2]);
        BigDecimal pendingAmount = toMoney(row[3]);
        return new ExpenseMonthlySummaryResponse(
                toInt(row[0]),
                toInt(row[1]),
                normalizeMoney(paidAmount.add(pendingAmount)),
                paidAmount,
                pendingAmount,
                toLong(row[4])
        );
    }

    private ExpenseYearlySummaryResponse toYearlySummary(Object[] row) {
        BigDecimal paidAmount = toMoney(row[1]);
        BigDecimal pendingAmount = toMoney(row[2]);
        return new ExpenseYearlySummaryResponse(
                toInt(row[0]),
                normalizeMoney(paidAmount.add(pendingAmount)),
                paidAmount,
                pendingAmount,
                toLong(row[3])
        );
    }

    private ExpenseCategorySummary toCategorySummary(Object[] row) {
        BigDecimal paidAmount = toMoney(row[1]);
        BigDecimal pendingAmount = toMoney(row[2]);
        return new ExpenseCategorySummary(
                (ExpenseCategory) row[0],
                normalizeMoney(paidAmount.add(pendingAmount)),
                paidAmount,
                pendingAmount,
                toLong(row[3])
        );
    }

    private ExpenseResponse toResponse(Expense expense) {
        Booking booking = expense.getBooking();
        return new ExpenseResponse(
                expense.getId(),
                expense.getTitle(),
                expense.getDescription(),
                expense.getCategory(),
                expense.getAmount(),
                expense.getExpenseDate(),
                expense.getPaymentMethod(),
                expense.getPaymentStatus(),
                expense.getReceiptUrl(),
                booking == null ? null : booking.getId(),
                booking == null ? null : booking.getBookingNumber(),
                expense.getNotes(),
                expense.getCreatedAt(),
                expense.getUpdatedAt()
        );
    }

    private BigDecimal normalizeMoney(BigDecimal amount) {
        return amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal zeroMoney() {
        return BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal toMoney(Object value) {
        if (value == null) {
            return zeroMoney();
        }
        if (value instanceof BigDecimal bigDecimal) {
            return normalizeMoney(bigDecimal);
        }
        return normalizeMoney(new BigDecimal(value.toString()));
    }

    private long toLong(Object value) {
        if (value == null) {
            return 0L;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        return Long.parseLong(value.toString());
    }

    private int toInt(Object value) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.parseInt(value.toString());
    }

    private LocalDate toLocalDate(Object value) {
        if (value instanceof LocalDate localDate) {
            return localDate;
        }
        if (value instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        throw new IllegalStateException("Unexpected date value: " + value);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
