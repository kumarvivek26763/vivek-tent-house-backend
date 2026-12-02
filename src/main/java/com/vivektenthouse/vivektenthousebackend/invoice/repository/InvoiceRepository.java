package com.vivektenthouse.vivektenthousebackend.invoice.repository;

import com.vivektenthouse.vivektenthousebackend.invoice.entity.Invoice;
import com.vivektenthouse.vivektenthousebackend.invoice.entity.InvoiceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    @Override
    @EntityGraph(attributePaths = {"customer", "booking"})
    Page<Invoice> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"customer", "booking", "items"})
    Optional<Invoice> findById(Long id);

    @EntityGraph(attributePaths = {"customer", "booking", "items"})
    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    @EntityGraph(attributePaths = {"customer", "booking", "items"})
    Optional<Invoice> findByBookingId(Long bookingId);

    boolean existsByBookingId(Long bookingId);

    boolean existsByBookingIdAndIdNot(Long bookingId, Long id);

    boolean existsByInvoiceNumber(String invoiceNumber);

    @EntityGraph(attributePaths = {"customer", "booking"})
    Page<Invoice> findByCustomerId(Long customerId, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "booking"})
    Page<Invoice> findByStatus(InvoiceStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "booking"})
    Page<Invoice> findByInvoiceDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "booking"})
    List<Invoice> findByStatusInAndBalanceDueGreaterThanOrderByDueDateAscIdAsc(
            Collection<InvoiceStatus> statuses,
            BigDecimal balanceDue
    );

    @EntityGraph(attributePaths = {"customer", "booking"})
    List<Invoice> findByStatusNot(InvoiceStatus status);

    @Query("select i.status, count(i) from Invoice i group by i.status")
    List<Object[]> countByStatusGrouped();

    @Query("select sum(i.totalAmount) from Invoice i where i.status <> :excludedStatus")
    BigDecimal sumTotalAmountExcludingStatus(@Param("excludedStatus") InvoiceStatus excludedStatus);

    @Query("select sum(i.amountPaid) from Invoice i where i.status <> :excludedStatus")
    BigDecimal sumAmountPaidExcludingStatus(@Param("excludedStatus") InvoiceStatus excludedStatus);

    @Query("""
            select sum(i.balanceDue)
            from Invoice i
            where i.status in :statuses
              and i.balanceDue > 0
            """)
    BigDecimal sumOutstandingBalance(@Param("statuses") Collection<InvoiceStatus> statuses);

    @Query("""
            select count(i)
            from Invoice i
            where i.status in :statuses
              and i.balanceDue > 0
            """)
    long countOutstanding(@Param("statuses") Collection<InvoiceStatus> statuses);
}
