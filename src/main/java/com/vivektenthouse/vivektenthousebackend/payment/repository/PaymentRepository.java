package com.vivektenthouse.vivektenthousebackend.payment.repository;

import com.vivektenthouse.vivektenthousebackend.payment.entity.Payment;
import com.vivektenthouse.vivektenthousebackend.payment.enums.PaymentStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Override
    @EntityGraph(attributePaths = "booking")
    List<Payment> findAll();

    @Override
    @EntityGraph(attributePaths = "booking")
    Optional<Payment> findById(Long id);

    @EntityGraph(attributePaths = "booking")
    List<Payment> findByBookingIdOrderByPaymentDateDescIdDesc(Long bookingId);

    @EntityGraph(attributePaths = "booking")
    List<Payment> findAllByOrderByPaymentDateDescIdDesc();

    @Query("""
            select sum(p.amount)
            from Payment p
            where p.booking.id = :bookingId
              and p.paymentStatus = :paymentStatus
            """)
    BigDecimal sumAmountByBookingIdAndPaymentStatus(@Param("bookingId") Long bookingId,
                                                    @Param("paymentStatus") PaymentStatus paymentStatus);
}
