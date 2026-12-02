package com.vivektenthouse.vivektenthousebackend.dashboard.repository;

import com.vivektenthouse.vivektenthousebackend.booking.entity.BookingStatus;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.BookingMonthlyResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.BookingStatusCountResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.ChartDataResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.ExpenseCategoryBreakdownResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.ExpenseChartDataResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.PopularServiceResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.RecentActivityResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.RecentCustomerResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.UpcomingBookingResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.enums.AnalyticsPeriod;
import com.vivektenthouse.vivektenthousebackend.expense.enums.ExpenseStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;

@Repository
public class DashboardRepository {

    private static final int MONEY_SCALE = 2;

    private final JdbcTemplate jdbcTemplate;

    public DashboardRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public OverviewData findOverview() {
        String sql = """
                SELECT
                    (SELECT COUNT(*) FROM customers) AS total_customers,
                    (SELECT COUNT(*) FROM bookings) AS total_bookings,
                    (SELECT COUNT(*) FROM staff WHERE employment_status = 'ACTIVE') AS active_staff,
                    (SELECT COUNT(*) FROM inventory_items) AS total_inventory_items,
                    (SELECT COUNT(*) FROM invoices) AS total_invoices,
                    (SELECT COALESCE(SUM(total_amount), 0) FROM bookings
                        WHERE status <> 'CANCELLED') AS total_revenue,
                    (SELECT COALESCE(SUM(amount), 0) FROM payments
                        WHERE payment_status = 'SUCCESS') AS paid_revenue,
                    (SELECT COALESCE(SUM(amount), 0) FROM expenses
                        WHERE payment_status <> 'CANCELLED') AS total_expenses,
                    (SELECT COALESCE(SUM(amount), 0) FROM expenses
                        WHERE payment_status = 'PENDING') AS pending_expenses,
                    (SELECT COALESCE(SUM(GREATEST(i.total_amount - COALESCE(sp.paid_amount, 0), 0)), 0)
                        FROM invoices i
                        LEFT JOIN (
                            SELECT booking_id, SUM(amount) AS paid_amount
                            FROM payments
                            WHERE payment_status = 'SUCCESS'
                            GROUP BY booking_id
                        ) sp ON sp.booking_id = i.booking_id
                        WHERE i.status IN ('ISSUED', 'PARTIALLY_PAID', 'OVERDUE')) AS outstanding_invoice_amount,
                    (SELECT COUNT(*) FROM inventory_items
                        WHERE available_quantity <= low_stock_threshold) AS inventory_low_stock_items,
                    (SELECT COUNT(*) FROM enquiries WHERE status = 'PENDING') AS pending_enquiries,
                    (SELECT COUNT(*) FROM bookings WHERE status = 'CONFIRMED') AS confirmed_bookings,
                    (SELECT COUNT(*) FROM bookings WHERE status = 'COMPLETED') AS completed_bookings,
                    GREATEST(
                        (SELECT COALESCE(SUM(total_amount), 0) FROM bookings
                            WHERE status <> 'CANCELLED')
                        - (SELECT COALESCE(SUM(amount), 0) FROM payments
                            WHERE payment_status = 'SUCCESS'),
                        0
                    ) AS pending_payments
                """;

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new OverviewData(
                rs.getLong("total_customers"),
                rs.getLong("total_bookings"),
                rs.getLong("active_staff"),
                rs.getLong("total_inventory_items"),
                rs.getLong("total_invoices"),
                money(rs.getBigDecimal("total_revenue")),
                money(rs.getBigDecimal("paid_revenue")),
                money(rs.getBigDecimal("pending_payments")),
                money(rs.getBigDecimal("total_expenses")),
                money(rs.getBigDecimal("pending_expenses")),
                money(rs.getBigDecimal("outstanding_invoice_amount")),
                rs.getLong("inventory_low_stock_items"),
                rs.getLong("pending_enquiries"),
                rs.getLong("confirmed_bookings"),
                rs.getLong("completed_bookings")
        ));
    }

    public List<ChartDataResponse> findRevenueBuckets(AnalyticsPeriod period, LocalDate startDate,
                                                      LocalDate endDate) {
        String startExpression = periodStartExpression(period, "payment_date");
        String endExpression = periodEndExpression(period, "payment_date");
        StringBuilder sql = new StringBuilder("""
                SELECT
                """)
                .append(startExpression)
                .append(" AS period_start, ")
                .append(endExpression)
                .append("""
                         AS period_end,
                        COALESCE(SUM(amount), 0) AS total_amount,
                        COUNT(*) AS payment_count
                        FROM payments
                        WHERE payment_status = 'SUCCESS'
                        """);

        List<Object> parameters = new ArrayList<>();
        appendDateTimeRange(sql, parameters, "payment_date", startDate, endDate);
        sql.append(" GROUP BY period_start, period_end ORDER BY period_start ASC");

        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> {
            LocalDate periodStart = rs.getDate("period_start").toLocalDate();
            LocalDate periodEnd = rs.getDate("period_end").toLocalDate();
            return new ChartDataResponse(
                    periodLabel(period, periodStart),
                    periodStart,
                    periodEnd,
                    money(rs.getBigDecimal("total_amount")),
                    rs.getLong("payment_count")
            );
        }, parameters.toArray());
    }

    public List<ExpenseChartDataResponse> findExpenseBuckets(AnalyticsPeriod period,
                                                             LocalDate startDate, LocalDate endDate) {
        String startExpression = periodStartExpression(period, "expense_date");
        String endExpression = periodEndExpression(period, "expense_date");
        StringBuilder sql = new StringBuilder("""
                SELECT
                """)
                .append(startExpression)
                .append(" AS period_start, ")
                .append(endExpression)
                .append("""
                         AS period_end,
                        COALESCE(SUM(CASE WHEN payment_status = 'PAID' THEN amount ELSE 0 END), 0) AS paid_amount,
                        COALESCE(SUM(CASE WHEN payment_status = 'PENDING' THEN amount ELSE 0 END), 0) AS pending_amount,
                        COUNT(*) AS expense_count
                        FROM expenses
                        WHERE payment_status <> 'CANCELLED'
                        """);

        List<Object> parameters = new ArrayList<>();
        appendDateRange(sql, parameters, "expense_date", startDate, endDate);
        sql.append(" GROUP BY period_start, period_end ORDER BY period_start ASC");

        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> {
            LocalDate periodStart = rs.getDate("period_start").toLocalDate();
            LocalDate periodEnd = rs.getDate("period_end").toLocalDate();
            BigDecimal paidAmount = money(rs.getBigDecimal("paid_amount"));
            BigDecimal pendingAmount = money(rs.getBigDecimal("pending_amount"));
            return new ExpenseChartDataResponse(
                    periodLabel(period, periodStart),
                    periodStart,
                    periodEnd,
                    paidAmount,
                    pendingAmount,
                    paidAmount.add(pendingAmount),
                    rs.getLong("expense_count")
            );
        }, parameters.toArray());
    }

    public List<ExpenseCategoryBreakdownResponse> findExpenseCategoryBreakdown(LocalDate startDate,
                                                                              LocalDate endDate) {
        StringBuilder sql = new StringBuilder("""
                SELECT
                    category,
                    COALESCE(SUM(CASE WHEN payment_status = 'PAID' THEN amount ELSE 0 END), 0) AS paid_amount,
                    COALESCE(SUM(CASE WHEN payment_status = 'PENDING' THEN amount ELSE 0 END), 0) AS pending_amount,
                    COUNT(*) AS expense_count
                FROM expenses
                WHERE payment_status <> 'CANCELLED'
                """);

        List<Object> parameters = new ArrayList<>();
        appendDateRange(sql, parameters, "expense_date", startDate, endDate);
        sql.append(" GROUP BY category ORDER BY SUM(amount) DESC, category ASC");

        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> {
            BigDecimal paidAmount = money(rs.getBigDecimal("paid_amount"));
            BigDecimal pendingAmount = money(rs.getBigDecimal("pending_amount"));
            return new ExpenseCategoryBreakdownResponse(
                    rs.getString("category"),
                    paidAmount,
                    pendingAmount,
                    paidAmount.add(pendingAmount),
                    rs.getLong("expense_count")
            );
        }, parameters.toArray());
    }

    public BookingCounts findBookingCounts() {
        String sql = """
                SELECT
                    COUNT(*) AS total_bookings,
                    COALESCE(SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END), 0) AS pending_bookings,
                    COALESCE(SUM(CASE WHEN status = 'CONFIRMED' THEN 1 ELSE 0 END), 0) AS confirmed_bookings,
                    COALESCE(SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END), 0) AS completed_bookings,
                    COALESCE(SUM(CASE WHEN status = 'CANCELLED' THEN 1 ELSE 0 END), 0) AS cancelled_bookings,
                    COALESCE(SUM(CASE WHEN status <> 'CANCELLED' THEN total_amount ELSE 0 END), 0) AS total_value
                FROM bookings
                """;

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new BookingCounts(
                rs.getLong("total_bookings"),
                rs.getLong("pending_bookings"),
                rs.getLong("confirmed_bookings"),
                rs.getLong("completed_bookings"),
                rs.getLong("cancelled_bookings"),
                money(rs.getBigDecimal("total_value"))
        ));
    }

    public List<PopularServiceResponse> findPopularServices(int limit) {
        String sql = """
                SELECT
                    s.id AS service_id,
                    s.name AS service_name,
                    s.category,
                    COUNT(DISTINCT bs.booking_id) AS booking_count,
                    COALESCE(SUM(bs.quantity), 0) AS total_quantity,
                    COALESCE(SUM(bs.subtotal), 0) AS total_value
                FROM booking_services bs
                JOIN bookings b ON b.id = bs.booking_id
                JOIN services s ON s.id = bs.service_id
                WHERE b.status <> 'CANCELLED'
                GROUP BY s.id, s.name, s.category
                ORDER BY booking_count DESC, total_quantity DESC, s.name ASC
                LIMIT ?
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> new PopularServiceResponse(
                rs.getLong("service_id"),
                rs.getString("service_name"),
                rs.getString("category"),
                rs.getLong("booking_count"),
                rs.getLong("total_quantity"),
                money(rs.getBigDecimal("total_value"))
        ), limit);
    }

    public List<BookingMonthlyResponse> findBookingMonthly(LocalDate startDate, LocalDate endDate) {
        String startExpression = periodStartExpression(AnalyticsPeriod.MONTHLY, "event_date");
        String endExpression = periodEndExpression(AnalyticsPeriod.MONTHLY, "event_date");
        StringBuilder sql = new StringBuilder("""
                SELECT
                """)
                .append(startExpression)
                .append(" AS period_start, ")
                .append(endExpression)
                .append("""
                         AS period_end,
                        COUNT(*) AS booking_count,
                        COALESCE(SUM(total_amount), 0) AS total_value
                        FROM bookings
                        WHERE status <> 'CANCELLED'
                        """);

        List<Object> parameters = new ArrayList<>();
        appendDateRange(sql, parameters, "event_date", startDate, endDate);
        sql.append(" GROUP BY period_start, period_end ORDER BY period_start ASC");

        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> {
            LocalDate periodStart = rs.getDate("period_start").toLocalDate();
            LocalDate periodEnd = rs.getDate("period_end").toLocalDate();
            return new BookingMonthlyResponse(
                    YearMonth.from(periodStart).toString(),
                    periodStart,
                    periodEnd,
                    rs.getLong("booking_count"),
                    money(rs.getBigDecimal("total_value"))
            );
        }, parameters.toArray());
    }

    public List<BookingStatusCountResponse> findBookingStatusCounts() {
        String sql = """
                SELECT status, COUNT(*) AS booking_count
                FROM bookings
                GROUP BY status
                ORDER BY status ASC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> new BookingStatusCountResponse(
                BookingStatus.valueOf(rs.getString("status")),
                rs.getLong("booking_count")
        ));
    }

    public List<UpcomingBookingResponse> findUpcomingBookings(int limit) {
        String sql = """
                SELECT
                    b.id,
                    b.booking_number,
                    c.name AS customer_name,
                    b.event_type,
                    b.event_date,
                    b.event_location,
                    b.status,
                    b.total_amount
                FROM bookings b
                JOIN customers c ON c.id = b.customer_id
                WHERE b.event_date >= ?
                  AND b.status NOT IN ('CANCELLED', 'COMPLETED')
                ORDER BY b.event_date ASC, b.id ASC
                LIMIT ?
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> new UpcomingBookingResponse(
                rs.getLong("id"),
                rs.getString("booking_number"),
                rs.getString("customer_name"),
                rs.getString("event_type"),
                rs.getDate("event_date").toLocalDate(),
                rs.getString("event_location"),
                BookingStatus.valueOf(rs.getString("status")),
                money(rs.getBigDecimal("total_amount"))
        ), LocalDate.now(), limit);
    }

    public CustomerCounts findCustomerCounts() {
        String sql = """
                SELECT
                    COUNT(*) AS total_customers,
                    (SELECT COUNT(*)
                     FROM (
                         SELECT customer_id
                         FROM bookings
                         WHERE status <> 'CANCELLED'
                         GROUP BY customer_id
                         HAVING COUNT(*) > 1
                     ) repeat_customers) AS repeat_customers
                FROM customers
                """;

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new CustomerCounts(
                rs.getLong("total_customers"),
                rs.getLong("repeat_customers")
        ));
    }

    public List<ChartDataResponse> findNewCustomerBuckets(LocalDate startDate, LocalDate endDate) {
        StringBuilder sql = new StringBuilder("""
                SELECT
                    CAST(DATE_FORMAT(created_at, '%Y-%m-01') AS DATE) AS period_start,
                    LAST_DAY(created_at) AS period_end,
                    COUNT(*) AS customer_count
                FROM customers
                WHERE 1 = 1
                """);

        List<Object> parameters = new ArrayList<>();
        appendDateTimeRange(sql, parameters, "created_at", startDate, endDate);
        sql.append(" GROUP BY period_start, period_end ORDER BY period_start ASC");

        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> {
            LocalDate periodStart = rs.getDate("period_start").toLocalDate();
            LocalDate periodEnd = rs.getDate("period_end").toLocalDate();
            return new ChartDataResponse(
                    YearMonth.from(periodStart).toString(),
                    periodStart,
                    periodEnd,
                    zeroMoney(),
                    rs.getLong("customer_count")
            );
        }, parameters.toArray());
    }

    public List<RecentCustomerResponse> findRecentCustomers(int limit) {
        String sql = """
                SELECT id, name, phone, created_at
                FROM customers
                ORDER BY created_at DESC, id DESC
                LIMIT ?
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> new RecentCustomerResponse(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("phone"),
                rs.getTimestamp("created_at").toLocalDateTime()
        ), limit);
    }

    public InventoryTotals findInventoryTotals() {
        String sql = """
                SELECT
                    COUNT(*) AS total_items,
                    COALESCE(SUM(total_quantity), 0) AS total_quantity,
                    COALESCE(SUM(available_quantity), 0) AS available_quantity,
                    COALESCE(SUM(allocated_quantity), 0) AS allocated_quantity,
                    COALESCE(SUM(damaged_quantity), 0) AS damaged_quantity,
                    COALESCE(SUM(lost_quantity), 0) AS lost_quantity,
                    COALESCE(SUM(CASE WHEN available_quantity <= low_stock_threshold
                        THEN 1 ELSE 0 END), 0) AS low_stock_items,
                    (SELECT COUNT(*)
                     FROM inventory_allocations
                     WHERE allocated_quantity - returned_quantity - damaged_quantity - lost_quantity > 0)
                        AS active_allocations
                FROM inventory_items
                """;

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new InventoryTotals(
                rs.getLong("total_items"),
                rs.getLong("total_quantity"),
                rs.getLong("available_quantity"),
                rs.getLong("allocated_quantity"),
                rs.getLong("damaged_quantity"),
                rs.getLong("lost_quantity"),
                rs.getLong("low_stock_items"),
                rs.getLong("active_allocations")
        ));
    }

    public List<RecentActivityResponse> findRecentActivity(int limit) {
        String sql = """
                SELECT activity_type, description, reference_id, reference_number, occurred_at
                FROM (
                    SELECT
                        'BOOKING' AS activity_type,
                        CONCAT('Booking ', booking_number, ' created') AS description,
                        id AS reference_id,
                        booking_number AS reference_number,
                        created_at AS occurred_at
                    FROM bookings

                    UNION ALL

                    SELECT
                        'PAYMENT' AS activity_type,
                        CONCAT('Payment recorded for booking ', b.booking_number) AS description,
                        p.id AS reference_id,
                        b.booking_number AS reference_number,
                        p.payment_date AS occurred_at
                    FROM payments p
                    JOIN bookings b ON b.id = p.booking_id

                    UNION ALL

                    SELECT
                        'ENQUIRY' AS activity_type,
                        CONCAT('Enquiry ', id, ' received for ', event_type) AS description,
                        id AS reference_id,
                        CONCAT('ENQ-', id) AS reference_number,
                        created_at AS occurred_at
                    FROM enquiries

                    UNION ALL

                    SELECT
                        'EXPENSE' AS activity_type,
                        CONCAT('Expense recorded: ', title) AS description,
                        id AS reference_id,
                        CONCAT('EXP-', id) AS reference_number,
                        created_at AS occurred_at
                    FROM expenses

                    UNION ALL

                    SELECT
                        'INVOICE' AS activity_type,
                        CONCAT('Invoice ', invoice_number, ' generated') AS description,
                        id AS reference_id,
                        invoice_number AS reference_number,
                        created_at AS occurred_at
                    FROM invoices
                ) activity
                ORDER BY occurred_at DESC, activity_type ASC
                LIMIT ?
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> new RecentActivityResponse(
                rs.getString("activity_type"),
                rs.getString("description"),
                rs.getLong("reference_id"),
                rs.getString("reference_number"),
                rs.getTimestamp("occurred_at").toLocalDateTime()
        ), limit);
    }

    public BigDecimal sumRevenue(LocalDate startDate, LocalDate endDate) {
        StringBuilder sql = new StringBuilder("""
                SELECT COALESCE(SUM(amount), 0) AS total_amount
                FROM payments
                WHERE payment_status = 'SUCCESS'
                """);

        List<Object> parameters = new ArrayList<>();
        appendDateTimeRange(sql, parameters, "payment_date", startDate, endDate);

        return jdbcTemplate.queryForObject(sql.toString(),
                (rs, rowNum) -> money(rs.getBigDecimal("total_amount")),
                parameters.toArray());
    }

    public BigDecimal sumExpenses(ExpenseStatus status, LocalDate startDate, LocalDate endDate) {
        StringBuilder sql = new StringBuilder("""
                SELECT COALESCE(SUM(amount), 0) AS total_amount
                FROM expenses
                WHERE payment_status = ?
                """);

        List<Object> parameters = new ArrayList<>();
        parameters.add(status.name());
        appendDateRange(sql, parameters, "expense_date", startDate, endDate);

        return jdbcTemplate.queryForObject(sql.toString(),
                (rs, rowNum) -> money(rs.getBigDecimal("total_amount")),
                parameters.toArray());
    }

    public BigDecimal sumPendingCustomerPayments(LocalDate startDate, LocalDate endDate) {
        StringBuilder sql = new StringBuilder("""
                WITH successful_payments AS (
                    SELECT booking_id, SUM(amount) AS paid_amount
                    FROM payments
                    WHERE payment_status = 'SUCCESS'
                    GROUP BY booking_id
                )
                SELECT COALESCE(SUM(GREATEST(b.total_amount - COALESCE(sp.paid_amount, 0), 0)), 0)
                    AS pending_amount
                FROM bookings b
                LEFT JOIN successful_payments sp ON sp.booking_id = b.id
                WHERE b.status <> 'CANCELLED'
                """);

        List<Object> parameters = new ArrayList<>();
        appendDateRange(sql, parameters, "b.event_date", startDate, endDate);

        return jdbcTemplate.queryForObject(sql.toString(),
                (rs, rowNum) -> money(rs.getBigDecimal("pending_amount")),
                parameters.toArray());
    }

    private void appendDateTimeRange(StringBuilder sql, List<Object> parameters, String column,
                                     LocalDate startDate, LocalDate endDate) {
        if (startDate != null) {
            sql.append(" AND ").append(column).append(" >= ?");
            parameters.add(startDate.atStartOfDay());
        }
        if (endDate != null) {
            sql.append(" AND ").append(column).append(" < ?");
            parameters.add(endDate.plusDays(1).atStartOfDay());
        }
    }

    private void appendDateRange(StringBuilder sql, List<Object> parameters, String column,
                                 LocalDate startDate, LocalDate endDate) {
        if (startDate != null) {
            sql.append(" AND ").append(column).append(" >= ?");
            parameters.add(startDate);
        }
        if (endDate != null) {
            sql.append(" AND ").append(column).append(" <= ?");
            parameters.add(endDate);
        }
    }

    private String periodStartExpression(AnalyticsPeriod period, String column) {
        return switch (period) {
            case DAILY -> "DATE(" + column + ")";
            case WEEKLY -> "DATE_SUB(DATE(" + column + "), INTERVAL WEEKDAY(" + column + ") DAY)";
            case MONTHLY -> "CAST(DATE_FORMAT(" + column + ", '%Y-%m-01') AS DATE)";
            case YEARLY -> "MAKEDATE(YEAR(" + column + "), 1)";
            case CUSTOM -> throw new IllegalArgumentException("Custom range must use a supported period");
        };
    }

    private String periodEndExpression(AnalyticsPeriod period, String column) {
        return switch (period) {
            case DAILY -> "DATE(" + column + ")";
            case WEEKLY -> "DATE_ADD(DATE_SUB(DATE(" + column
                    + "), INTERVAL WEEKDAY(" + column + ") DAY), INTERVAL 6 DAY)";
            case MONTHLY -> "LAST_DAY(" + column + ")";
            case YEARLY -> "DATE_SUB(MAKEDATE(YEAR(" + column + ") + 1, 1), INTERVAL 1 DAY)";
            case CUSTOM -> throw new IllegalArgumentException("Custom range must use a supported period");
        };
    }

    private String periodLabel(AnalyticsPeriod period, LocalDate periodStart) {
        return switch (period) {
            case WEEKLY -> {
                int week = periodStart.get(WeekFields.ISO.weekOfWeekBasedYear());
                int year = periodStart.get(WeekFields.ISO.weekBasedYear());
                yield year + "-W" + String.format("%02d", week);
            }
            case MONTHLY -> YearMonth.from(periodStart).toString();
            case YEARLY -> String.valueOf(periodStart.getYear());
            default -> periodStart.toString();
        };
    }

    private BigDecimal money(BigDecimal amount) {
        return amount == null ? zeroMoney() : amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal zeroMoney() {
        return BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    public static final class OverviewData {

        public final long totalCustomers;
        public final long totalBookings;
        public final long activeStaff;
        public final long totalInventoryItems;
        public final long totalInvoices;
        public final BigDecimal totalRevenue;
        public final BigDecimal paidRevenue;
        public final BigDecimal pendingPayments;
        public final BigDecimal totalExpenses;
        public final BigDecimal pendingExpenses;
        public final BigDecimal outstandingInvoiceAmount;
        public final long inventoryLowStockItems;
        public final long pendingEnquiries;
        public final long confirmedBookings;
        public final long completedBookings;

        public OverviewData(long totalCustomers, long totalBookings, long activeStaff,
                            long totalInventoryItems, long totalInvoices,
                            BigDecimal totalRevenue, BigDecimal paidRevenue,
                            BigDecimal pendingPayments, BigDecimal totalExpenses,
                            BigDecimal pendingExpenses, BigDecimal outstandingInvoiceAmount,
                            long inventoryLowStockItems, long pendingEnquiries,
                            long confirmedBookings, long completedBookings) {
            this.totalCustomers = totalCustomers;
            this.totalBookings = totalBookings;
            this.activeStaff = activeStaff;
            this.totalInventoryItems = totalInventoryItems;
            this.totalInvoices = totalInvoices;
            this.totalRevenue = totalRevenue;
            this.paidRevenue = paidRevenue;
            this.pendingPayments = pendingPayments;
            this.totalExpenses = totalExpenses;
            this.pendingExpenses = pendingExpenses;
            this.outstandingInvoiceAmount = outstandingInvoiceAmount;
            this.inventoryLowStockItems = inventoryLowStockItems;
            this.pendingEnquiries = pendingEnquiries;
            this.confirmedBookings = confirmedBookings;
            this.completedBookings = completedBookings;
        }
    }

    public static final class BookingCounts {

        public final long totalBookings;
        public final long pendingBookings;
        public final long confirmedBookings;
        public final long completedBookings;
        public final long cancelledBookings;
        public final BigDecimal totalBookingValue;

        public BookingCounts(long totalBookings, long pendingBookings, long confirmedBookings,
                             long completedBookings, long cancelledBookings,
                             BigDecimal totalBookingValue) {
            this.totalBookings = totalBookings;
            this.pendingBookings = pendingBookings;
            this.confirmedBookings = confirmedBookings;
            this.completedBookings = completedBookings;
            this.cancelledBookings = cancelledBookings;
            this.totalBookingValue = totalBookingValue;
        }
    }

    public static final class CustomerCounts {

        public final long totalCustomers;
        public final long repeatCustomers;

        public CustomerCounts(long totalCustomers, long repeatCustomers) {
            this.totalCustomers = totalCustomers;
            this.repeatCustomers = repeatCustomers;
        }
    }

    public static final class InventoryTotals {

        public final long totalItems;
        public final long totalQuantity;
        public final long availableQuantity;
        public final long allocatedQuantity;
        public final long damagedQuantity;
        public final long lostQuantity;
        public final long lowStockItems;
        public final long activeAllocations;

        public InventoryTotals(long totalItems, long totalQuantity, long availableQuantity,
                               long allocatedQuantity, long damagedQuantity, long lostQuantity,
                               long lowStockItems, long activeAllocations) {
            this.totalItems = totalItems;
            this.totalQuantity = totalQuantity;
            this.availableQuantity = availableQuantity;
            this.allocatedQuantity = allocatedQuantity;
            this.damagedQuantity = damagedQuantity;
            this.lostQuantity = lostQuantity;
            this.lowStockItems = lowStockItems;
            this.activeAllocations = activeAllocations;
        }
    }
}
