package com.vivektenthouse.vivektenthousebackend.expense.repository;

import com.vivektenthouse.vivektenthousebackend.expense.entity.Expense;
import com.vivektenthouse.vivektenthousebackend.expense.enums.ExpenseCategory;
import com.vivektenthouse.vivektenthousebackend.expense.enums.ExpenseStatus;
import com.vivektenthouse.vivektenthousebackend.expense.enums.PaymentMethod;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    @Override
    @EntityGraph(attributePaths = "booking")
    List<Expense> findAll();

    @Override
    @EntityGraph(attributePaths = "booking")
    Optional<Expense> findById(Long id);

    @EntityGraph(attributePaths = "booking")
    List<Expense> findAllByOrderByExpenseDateDescIdDesc();

    @EntityGraph(attributePaths = "booking")
    List<Expense> findByCategoryOrderByExpenseDateDescIdDesc(ExpenseCategory category);

    @EntityGraph(attributePaths = "booking")
    List<Expense> findByPaymentStatusOrderByExpenseDateDescIdDesc(ExpenseStatus paymentStatus);

    @EntityGraph(attributePaths = "booking")
    List<Expense> findByPaymentMethodOrderByExpenseDateDescIdDesc(PaymentMethod paymentMethod);

    @EntityGraph(attributePaths = "booking")
    List<Expense> findByBookingIdOrderByExpenseDateDescIdDesc(Long bookingId);

    @EntityGraph(attributePaths = "booking")
    List<Expense> findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(LocalDate startDate, LocalDate endDate);

    @Query("""
            select coalesce(sum(e.amount), 0)
            from Expense e
            where e.expenseDate between :startDate and :endDate
              and e.paymentStatus <> :cancelledStatus
            """)
    BigDecimal sumAmountByDateRangeExcludingStatus(@Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate,
                                                   @Param("cancelledStatus") ExpenseStatus cancelledStatus);

    @Query("""
            select e.category,
                   coalesce(sum(case when e.paymentStatus = :paidStatus then e.amount end), 0),
                   coalesce(sum(case when e.paymentStatus = :pendingStatus then e.amount end), 0),
                   count(e)
            from Expense e
            where e.paymentStatus <> :cancelledStatus
            group by e.category
            order by e.category asc
            """)
    List<Object[]> aggregateByCategory(@Param("paidStatus") ExpenseStatus paidStatus,
                                       @Param("pendingStatus") ExpenseStatus pendingStatus,
                                       @Param("cancelledStatus") ExpenseStatus cancelledStatus);

    @Query("""
            select e.paymentStatus,
                   coalesce(sum(e.amount), 0),
                   count(e)
            from Expense e
            group by e.paymentStatus
            """)
    List<Object[]> aggregateByStatus();

    @Query("""
            select e.expenseDate,
                   coalesce(sum(case when e.paymentStatus = :paidStatus then e.amount end), 0),
                   coalesce(sum(case when e.paymentStatus = :pendingStatus then e.amount end), 0),
                   count(e)
            from Expense e
            where e.paymentStatus <> :cancelledStatus
            group by e.expenseDate
            order by e.expenseDate desc
            """)
    List<Object[]> aggregateDaily(@Param("paidStatus") ExpenseStatus paidStatus,
                                  @Param("pendingStatus") ExpenseStatus pendingStatus,
                                  @Param("cancelledStatus") ExpenseStatus cancelledStatus);

    @Query("""
            select year(e.expenseDate), month(e.expenseDate),
                   coalesce(sum(case when e.paymentStatus = :paidStatus then e.amount end), 0),
                   coalesce(sum(case when e.paymentStatus = :pendingStatus then e.amount end), 0),
                   count(e)
            from Expense e
            where e.paymentStatus <> :cancelledStatus
            group by year(e.expenseDate), month(e.expenseDate)
            order by year(e.expenseDate) desc, month(e.expenseDate) desc
            """)
    List<Object[]> aggregateMonthly(@Param("paidStatus") ExpenseStatus paidStatus,
                                    @Param("pendingStatus") ExpenseStatus pendingStatus,
                                    @Param("cancelledStatus") ExpenseStatus cancelledStatus);

    @Query("""
            select year(e.expenseDate),
                   coalesce(sum(case when e.paymentStatus = :paidStatus then e.amount end), 0),
                   coalesce(sum(case when e.paymentStatus = :pendingStatus then e.amount end), 0),
                   count(e)
            from Expense e
            where e.paymentStatus <> :cancelledStatus
            group by year(e.expenseDate)
            order by year(e.expenseDate) desc
            """)
    List<Object[]> aggregateYearly(@Param("paidStatus") ExpenseStatus paidStatus,
                                   @Param("pendingStatus") ExpenseStatus pendingStatus,
                                   @Param("cancelledStatus") ExpenseStatus cancelledStatus);
}
