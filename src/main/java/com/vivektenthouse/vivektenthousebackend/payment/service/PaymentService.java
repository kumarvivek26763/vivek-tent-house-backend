package com.vivektenthouse.vivektenthousebackend.payment.service;

import com.vivektenthouse.vivektenthousebackend.booking.entity.Booking;
import com.vivektenthouse.vivektenthousebackend.booking.entity.BookingStatus;
import com.vivektenthouse.vivektenthousebackend.booking.repository.BookingRepository;
import com.vivektenthouse.vivektenthousebackend.payment.dto.PaymentRequest;
import com.vivektenthouse.vivektenthousebackend.payment.dto.PaymentResponse;
import com.vivektenthouse.vivektenthousebackend.payment.dto.PaymentSummaryResponse;
import com.vivektenthouse.vivektenthousebackend.payment.entity.Payment;
import com.vivektenthouse.vivektenthousebackend.payment.enums.PaymentStatus;
import com.vivektenthouse.vivektenthousebackend.payment.enums.PaymentSummaryStatus;
import com.vivektenthouse.vivektenthousebackend.payment.exception.InvalidPaymentRequestException;
import com.vivektenthouse.vivektenthousebackend.payment.exception.PaymentConflictException;
import com.vivektenthouse.vivektenthousebackend.payment.repository.PaymentRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    private static final int MONEY_SCALE = 2;

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    public PaymentService(PaymentRepository paymentRepository, BookingRepository bookingRepository) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public PaymentResponse recordPayment(PaymentRequest request) {
        Booking booking = findBooking(request.getBookingId());
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new PaymentConflictException("Cannot record a payment for a cancelled booking");
        }

        BigDecimal amount = normalizeAmount(request.getAmount());
        PaymentStatus paymentStatus = request.getPaymentStatus() == null
                ? PaymentStatus.SUCCESS
                : request.getPaymentStatus();

        if (paymentStatus == PaymentStatus.REFUNDED) {
            throw new InvalidPaymentRequestException(
                    "A new payment cannot be recorded with status REFUNDED; record it as SUCCESS and then refund it");
        }

        if (paymentStatus == PaymentStatus.SUCCESS) {
            BigDecimal remainingBalance = calculateRemainingBalance(booking);
            if (amount.compareTo(remainingBalance) > 0) {
                throw new PaymentConflictException("Payment amount " + amount.toPlainString()
                        + " exceeds the remaining balance of " + remainingBalance.toPlainString());
            }
        }

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(amount);
        payment.setPaymentType(request.getPaymentType());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPaymentStatus(paymentStatus);
        payment.setTransactionReference(trimToNull(request.getTransactionReference()));
        payment.setNotes(trimToNull(request.getNotes()));
        payment.setPaymentDate(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);
        return toResponse(savedPayment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentHistory() {
        return paymentRepository.findAllByOrderByPaymentDateDescIdDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long id) {
        return toResponse(findPayment(id));
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByBookingId(Long bookingId) {
        ensureBookingExists(bookingId);
        return paymentRepository.findByBookingIdOrderByPaymentDateDescIdDesc(bookingId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public PaymentResponse updatePaymentStatus(Long id, PaymentStatus newStatus) {
        Payment payment = findPayment(id);
        PaymentStatus currentStatus = payment.getPaymentStatus();

        if (currentStatus == newStatus) {
            return toResponse(payment);
        }

        if (currentStatus != PaymentStatus.SUCCESS || newStatus != PaymentStatus.REFUNDED) {
            throw new PaymentConflictException("Invalid payment status transition from "
                    + currentStatus + " to " + newStatus);
        }

        payment.setPaymentStatus(newStatus);
        Payment updatedPayment = paymentRepository.save(payment);
        return toResponse(updatedPayment);
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalPaidAmount(Long bookingId) {
        ensureBookingExists(bookingId);
        return calculateSuccessfulTotal(bookingId);
    }

    @Transactional(readOnly = true)
    public BigDecimal getRemainingBalance(Long bookingId) {
        Booking booking = findBooking(bookingId);
        return calculateRemainingBalance(booking);
    }

    @Transactional(readOnly = true)
    public PaymentSummaryResponse getPaymentSummary(Long bookingId) {
        Booking booking = findBooking(bookingId);
        BigDecimal totalPaid = calculateSuccessfulTotal(bookingId);
        BigDecimal remainingBalance = normalizeMoney(booking.getTotalAmount().subtract(totalPaid));

        PaymentSummaryResponse response = new PaymentSummaryResponse();
        response.setBookingId(booking.getId());
        response.setBookingNumber(booking.getBookingNumber());
        response.setBookingTotalAmount(normalizeMoney(booking.getTotalAmount()));
        response.setTotalSuccessfulPayments(totalPaid);
        response.setRemainingBalance(remainingBalance);
        response.setPaymentStatus(resolveSummaryStatus(booking.getTotalAmount(), totalPaid));
        return response;
    }

    private Booking findBooking(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with id: " + bookingId));
    }

    private void ensureBookingExists(Long bookingId) {
        if (!bookingRepository.existsById(bookingId)) {
            throw new EntityNotFoundException("Booking not found with id: " + bookingId);
        }
    }

    private Payment findPayment(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found with id: " + id));
    }

    private BigDecimal calculateSuccessfulTotal(Long bookingId) {
        BigDecimal successfulTotal = paymentRepository.sumAmountByBookingIdAndPaymentStatus(
                bookingId,
                PaymentStatus.SUCCESS
        );
        return successfulTotal == null ? BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP)
                : normalizeMoney(successfulTotal);
    }

    private BigDecimal calculateRemainingBalance(Booking booking) {
        BigDecimal successfulTotal = calculateSuccessfulTotal(booking.getId());
        return normalizeMoney(booking.getTotalAmount().subtract(successfulTotal));
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidPaymentRequestException("Payment amount is required");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidPaymentRequestException("Payment amount must be greater than zero");
        }
        return normalizeMoney(amount);
    }

    private BigDecimal normalizeMoney(BigDecimal amount) {
        return amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    private PaymentSummaryStatus resolveSummaryStatus(BigDecimal bookingTotal, BigDecimal totalPaid) {
        if (totalPaid.compareTo(BigDecimal.ZERO) == 0) {
            return PaymentSummaryStatus.UNPAID;
        }

        int comparison = totalPaid.compareTo(bookingTotal);
        if (comparison < 0) {
            return PaymentSummaryStatus.PARTIALLY_PAID;
        }
        if (comparison == 0) {
            return PaymentSummaryStatus.PAID;
        }
        return PaymentSummaryStatus.OVERPAID;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getBooking().getId(),
                payment.getBooking().getBookingNumber(),
                payment.getAmount(),
                payment.getPaymentType(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getTransactionReference(),
                payment.getNotes(),
                payment.getPaymentDate(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}
