package com.vivektenthouse.vivektenthousebackend.dashboard.service;

import com.vivektenthouse.vivektenthousebackend.booking.entity.BookingStatus;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.BookingAnalyticsResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.BookingMonthlyResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.BookingStatusCountResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.ChartDataResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.CustomerAnalyticsResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.DashboardOverviewResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.ExpenseCategoryBreakdownResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.ExpenseChartDataResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.ExpenseSummaryResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.InventoryAnalyticsResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.LowStockItemResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.PopularServiceResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.ProfitLossResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.RecentActivityResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.RecentCustomerResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.RevenueSummaryResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.UpcomingBookingResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.enums.AnalyticsPeriod;
import com.vivektenthouse.vivektenthousebackend.dashboard.exception.InvalidDashboardRequestException;
import com.vivektenthouse.vivektenthousebackend.dashboard.repository.DashboardRepository;
import com.vivektenthouse.vivektenthousebackend.expense.enums.ExpenseStatus;
import com.vivektenthouse.vivektenthousebackend.inventory.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private static final int MONEY_SCALE = 2;
    private static final int TOP_SERVICES_LIMIT = 10;
    private static final int UPCOMING_BOOKINGS_MAX_LIMIT = 50;
    private static final int RECENT_CUSTOMERS_MAX_LIMIT = 50;
    private static final int RECENT_ACTIVITY_MAX_LIMIT = 100;

    private static final String PROFIT_LOSS_BASIS =
            "Cash-basis operating summary using successful payments and paid expenses; "
                    + "pending customer payments are based on non-cancelled bookings in the selected "
                    + "event-date range. This is not a complete accounting or tax report.";

    private final DashboardRepository dashboardRepository;
    private final InventoryRepository inventoryRepository;

    public DashboardService(DashboardRepository dashboardRepository,
                            InventoryRepository inventoryRepository) {
        this.dashboardRepository = dashboardRepository;
        this.inventoryRepository = inventoryRepository;
    }

    public DashboardOverviewResponse getDashboardOverview() {
        DashboardRepository.OverviewData data = dashboardRepository.findOverview();
        return new DashboardOverviewResponse(
                data.totalCustomers,
                data.totalBookings,
                data.activeStaff,
                data.totalInventoryItems,
                data.totalInvoices,
                data.totalRevenue,
                data.paidRevenue,
                data.pendingPayments,
                data.totalExpenses,
                data.pendingExpenses,
                data.outstandingInvoiceAmount,
                data.inventoryLowStockItems,
                data.pendingEnquiries,
                data.confirmedBookings,
                data.completedBookings
        );
    }

    public RevenueSummaryResponse getRevenue(AnalyticsPeriod period, LocalDate startDate,
                                             LocalDate endDate) {
        validatePeriod(period);
        validateOptionalRange(startDate, endDate);

        List<ChartDataResponse> data = dashboardRepository.findRevenueBuckets(period, startDate, endDate);
        BigDecimal totalRevenue = zeroMoney();
        long paymentCount = 0L;
        for (ChartDataResponse point : data) {
            totalRevenue = totalRevenue.add(point.getAmount());
            paymentCount += point.getCount();
        }

        return new RevenueSummaryResponse(
                period.name(),
                startDate,
                endDate,
                normalizeMoney(totalRevenue),
                paymentCount,
                data
        );
    }

    public RevenueSummaryResponse getCustomRevenue(LocalDate startDate, LocalDate endDate) {
        validateRequiredRange(startDate, endDate);

        List<ChartDataResponse> data = dashboardRepository.findRevenueBuckets(
                AnalyticsPeriod.DAILY, startDate, endDate);
        BigDecimal totalRevenue = zeroMoney();
        long paymentCount = 0L;
        for (ChartDataResponse point : data) {
            totalRevenue = totalRevenue.add(point.getAmount());
            paymentCount += point.getCount();
        }

        return new RevenueSummaryResponse(
                AnalyticsPeriod.CUSTOM.name(),
                startDate,
                endDate,
                normalizeMoney(totalRevenue),
                paymentCount,
                data
        );
    }

    public ExpenseSummaryResponse getExpenses(AnalyticsPeriod period, LocalDate startDate,
                                              LocalDate endDate) {
        validatePeriod(period);
        validateOptionalRange(startDate, endDate);

        List<ExpenseChartDataResponse> data = dashboardRepository.findExpenseBuckets(
                period, startDate, endDate);
        BigDecimal totalPaid = zeroMoney();
        BigDecimal totalPending = zeroMoney();
        long expenseCount = 0L;
        for (ExpenseChartDataResponse point : data) {
            totalPaid = totalPaid.add(point.getPaidAmount());
            totalPending = totalPending.add(point.getPendingAmount());
            expenseCount += point.getExpenseCount();
        }

        BigDecimal totalExpenses = totalPaid.add(totalPending);
        return new ExpenseSummaryResponse(
                period.name(),
                startDate,
                endDate,
                normalizeMoney(totalPaid),
                normalizeMoney(totalPending),
                normalizeMoney(totalExpenses),
                expenseCount,
                data
        );
    }

    public ExpenseSummaryResponse getCustomExpenses(LocalDate startDate, LocalDate endDate) {
        validateRequiredRange(startDate, endDate);

        List<ExpenseChartDataResponse> data = dashboardRepository.findExpenseBuckets(
                AnalyticsPeriod.DAILY, startDate, endDate);
        BigDecimal totalPaid = zeroMoney();
        BigDecimal totalPending = zeroMoney();
        long expenseCount = 0L;
        for (ExpenseChartDataResponse point : data) {
            totalPaid = totalPaid.add(point.getPaidAmount());
            totalPending = totalPending.add(point.getPendingAmount());
            expenseCount += point.getExpenseCount();
        }

        BigDecimal totalExpenses = totalPaid.add(totalPending);
        return new ExpenseSummaryResponse(
                AnalyticsPeriod.CUSTOM.name(),
                startDate,
                endDate,
                normalizeMoney(totalPaid),
                normalizeMoney(totalPending),
                normalizeMoney(totalExpenses),
                expenseCount,
                data
        );
    }

    public List<ExpenseCategoryBreakdownResponse> getExpenseCategoryBreakdown(LocalDate startDate,
                                                                              LocalDate endDate) {
        validateOptionalRange(startDate, endDate);
        return dashboardRepository.findExpenseCategoryBreakdown(startDate, endDate);
    }

    public ProfitLossResponse getProfitLoss(LocalDate startDate, LocalDate endDate) {
        validateOptionalRange(startDate, endDate);

        BigDecimal cashReceivedRevenue = dashboardRepository.sumRevenue(startDate, endDate);
        BigDecimal paidBusinessExpenses = dashboardRepository.sumExpenses(
                ExpenseStatus.PAID, startDate, endDate);
        BigDecimal pendingCustomerPayments = dashboardRepository.sumPendingCustomerPayments(
                startDate, endDate);
        BigDecimal unpaidBusinessExpenses = dashboardRepository.sumExpenses(
                ExpenseStatus.PENDING, startDate, endDate);

        BigDecimal netOperatingProfit = normalizeMoney(
                cashReceivedRevenue.subtract(paidBusinessExpenses));

        return new ProfitLossResponse(
                startDate,
                endDate,
                normalizeMoney(cashReceivedRevenue),
                normalizeMoney(paidBusinessExpenses),
                netOperatingProfit,
                normalizeMoney(pendingCustomerPayments),
                normalizeMoney(unpaidBusinessExpenses),
                PROFIT_LOSS_BASIS
        );
    }

    public BookingAnalyticsResponse getBookingAnalytics() {
        DashboardRepository.BookingCounts counts = dashboardRepository.findBookingCounts();
        List<PopularServiceResponse> popularServices =
                dashboardRepository.findPopularServices(TOP_SERVICES_LIMIT);

        return new BookingAnalyticsResponse(
                counts.totalBookings,
                counts.pendingBookings,
                counts.confirmedBookings,
                counts.completedBookings,
                counts.cancelledBookings,
                counts.totalBookingValue,
                popularServices
        );
    }

    public List<BookingMonthlyResponse> getBookingMonthly(LocalDate startDate, LocalDate endDate) {
        validateOptionalRange(startDate, endDate);
        return dashboardRepository.findBookingMonthly(startDate, endDate);
    }

    public List<BookingStatusCountResponse> getBookingStatusCounts() {
        Map<BookingStatus, Long> counts = new EnumMap<>(BookingStatus.class);
        for (BookingStatus status : BookingStatus.values()) {
            counts.put(status, 0L);
        }
        for (BookingStatusCountResponse row : dashboardRepository.findBookingStatusCounts()) {
            counts.put(row.getStatus(), row.getCount());
        }

        return counts.entrySet().stream()
                .map(entry -> new BookingStatusCountResponse(entry.getKey(), entry.getValue()))
                .toList();
    }

    public List<UpcomingBookingResponse> getUpcomingBookings(int limit) {
        int resolvedLimit = resolveLimit(limit, UPCOMING_BOOKINGS_MAX_LIMIT, "limit");
        return dashboardRepository.findUpcomingBookings(resolvedLimit);
    }

    public CustomerAnalyticsResponse getCustomerAnalytics() {
        DashboardRepository.CustomerCounts counts = dashboardRepository.findCustomerCounts();
        List<ChartDataResponse> newCustomersByMonth =
                dashboardRepository.findNewCustomerBuckets(null, null);

        String currentMonth = YearMonth.now().toString();
        long newCustomersThisMonth = newCustomersByMonth.stream()
                .filter(point -> currentMonth.equals(point.getLabel()))
                .mapToLong(ChartDataResponse::getCount)
                .sum();

        BigDecimal repeatCustomerRate = zeroMoney();
        if (counts.totalCustomers > 0) {
            repeatCustomerRate = BigDecimal.valueOf(counts.repeatCustomers)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(counts.totalCustomers), MONEY_SCALE, RoundingMode.HALF_UP);
        }

        return new CustomerAnalyticsResponse(
                counts.totalCustomers,
                counts.repeatCustomers,
                repeatCustomerRate,
                newCustomersThisMonth,
                newCustomersByMonth
        );
    }

    public List<RecentCustomerResponse> getRecentCustomers(int limit) {
        int resolvedLimit = resolveLimit(limit, RECENT_CUSTOMERS_MAX_LIMIT, "limit");
        return dashboardRepository.findRecentCustomers(resolvedLimit);
    }

    public InventoryAnalyticsResponse getInventoryAnalytics() {
        DashboardRepository.InventoryTotals totals = dashboardRepository.findInventoryTotals();
        return new InventoryAnalyticsResponse(
                totals.totalItems,
                totals.totalQuantity,
                totals.availableQuantity,
                totals.allocatedQuantity,
                totals.damagedQuantity,
                totals.lostQuantity,
                totals.lowStockItems,
                totals.activeAllocations
        );
    }

    public List<LowStockItemResponse> getLowStockItems() {
        return inventoryRepository.findLowStockItems().stream()
                .map(item -> new LowStockItemResponse(
                        item.getId(),
                        item.getName(),
                        item.getCategory(),
                        item.getAvailableQuantity(),
                        item.getLowStockThreshold(),
                        item.getUnit()
                ))
                .toList();
    }

    public List<RecentActivityResponse> getRecentActivity(int limit) {
        int resolvedLimit = resolveLimit(limit, RECENT_ACTIVITY_MAX_LIMIT, "limit");
        return dashboardRepository.findRecentActivity(resolvedLimit);
    }

    private void validatePeriod(AnalyticsPeriod period) {
        if (period == null || period == AnalyticsPeriod.CUSTOM) {
            throw new InvalidDashboardRequestException("Unsupported analytics period");
        }
    }

    private void validateRequiredRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new InvalidDashboardRequestException("startDate and endDate are required");
        }
        if (startDate.isAfter(endDate)) {
            throw new InvalidDashboardRequestException("startDate must not be after endDate");
        }
    }

    private void validateOptionalRange(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new InvalidDashboardRequestException("startDate must not be after endDate");
        }
    }

    private int resolveLimit(int limit, int maxLimit, String name) {
        if (limit <= 0) {
            throw new InvalidDashboardRequestException(name + " must be greater than zero");
        }
        return Math.min(limit, maxLimit);
    }

    private BigDecimal normalizeMoney(BigDecimal amount) {
        return amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal zeroMoney() {
        return BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
