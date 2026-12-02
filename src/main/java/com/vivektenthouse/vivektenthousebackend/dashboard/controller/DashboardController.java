package com.vivektenthouse.vivektenthousebackend.dashboard.controller;

import com.vivektenthouse.vivektenthousebackend.dashboard.dto.BookingAnalyticsResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.BookingMonthlyResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.BookingStatusCountResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.CustomerAnalyticsResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.DashboardOverviewResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.ExpenseCategoryBreakdownResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.ExpenseSummaryResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.InventoryAnalyticsResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.LowStockItemResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.ProfitLossResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.RecentActivityResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.RecentCustomerResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.RevenueSummaryResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.dto.UpcomingBookingResponse;
import com.vivektenthouse.vivektenthousebackend.dashboard.enums.AnalyticsPeriod;
import com.vivektenthouse.vivektenthousebackend.dashboard.service.DashboardService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/overview")
    public ResponseEntity<DashboardOverviewResponse> getDashboardOverview() {
        return ResponseEntity.ok(dashboardService.getDashboardOverview());
    }

    @GetMapping("/revenue/daily")
    public ResponseEntity<RevenueSummaryResponse> getDailyRevenue(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(dashboardService.getRevenue(AnalyticsPeriod.DAILY, startDate, endDate));
    }

    @GetMapping("/revenue/weekly")
    public ResponseEntity<RevenueSummaryResponse> getWeeklyRevenue(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(dashboardService.getRevenue(AnalyticsPeriod.WEEKLY, startDate, endDate));
    }

    @GetMapping("/revenue/monthly")
    public ResponseEntity<RevenueSummaryResponse> getMonthlyRevenue(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(dashboardService.getRevenue(AnalyticsPeriod.MONTHLY, startDate, endDate));
    }

    @GetMapping("/revenue/yearly")
    public ResponseEntity<RevenueSummaryResponse> getYearlyRevenue(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(dashboardService.getRevenue(AnalyticsPeriod.YEARLY, startDate, endDate));
    }

    @GetMapping("/revenue/custom")
    public ResponseEntity<RevenueSummaryResponse> getCustomRevenue(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(dashboardService.getCustomRevenue(startDate, endDate));
    }

    @GetMapping("/expenses/daily")
    public ResponseEntity<ExpenseSummaryResponse> getDailyExpenses(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(dashboardService.getExpenses(AnalyticsPeriod.DAILY, startDate, endDate));
    }

    @GetMapping("/expenses/monthly")
    public ResponseEntity<ExpenseSummaryResponse> getMonthlyExpenses(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(dashboardService.getExpenses(AnalyticsPeriod.MONTHLY, startDate, endDate));
    }

    @GetMapping("/expenses/yearly")
    public ResponseEntity<ExpenseSummaryResponse> getYearlyExpenses(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(dashboardService.getExpenses(AnalyticsPeriod.YEARLY, startDate, endDate));
    }

    @GetMapping("/expenses/by-category")
    public ResponseEntity<List<ExpenseCategoryBreakdownResponse>> getExpensesByCategory(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(dashboardService.getExpenseCategoryBreakdown(startDate, endDate));
    }

    @GetMapping("/expenses/custom")
    public ResponseEntity<ExpenseSummaryResponse> getCustomExpenses(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(dashboardService.getCustomExpenses(startDate, endDate));
    }

    @GetMapping("/profit-loss")
    public ResponseEntity<ProfitLossResponse> getProfitLoss(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(dashboardService.getProfitLoss(startDate, endDate));
    }

    @GetMapping("/bookings/summary")
    public ResponseEntity<BookingAnalyticsResponse> getBookingSummary() {
        return ResponseEntity.ok(dashboardService.getBookingAnalytics());
    }

    @GetMapping("/bookings/monthly")
    public ResponseEntity<List<BookingMonthlyResponse>> getBookingMonthly(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(dashboardService.getBookingMonthly(startDate, endDate));
    }

    @GetMapping("/bookings/status")
    public ResponseEntity<List<BookingStatusCountResponse>> getBookingStatusCounts() {
        return ResponseEntity.ok(dashboardService.getBookingStatusCounts());
    }

    @GetMapping("/bookings/upcoming")
    public ResponseEntity<List<UpcomingBookingResponse>> getUpcomingBookings(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(dashboardService.getUpcomingBookings(limit));
    }

    @GetMapping("/customers/summary")
    public ResponseEntity<CustomerAnalyticsResponse> getCustomerSummary() {
        return ResponseEntity.ok(dashboardService.getCustomerAnalytics());
    }

    @GetMapping("/customers/recent")
    public ResponseEntity<List<RecentCustomerResponse>> getRecentCustomers(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(dashboardService.getRecentCustomers(limit));
    }

    @GetMapping("/inventory/summary")
    public ResponseEntity<InventoryAnalyticsResponse> getInventorySummary() {
        return ResponseEntity.ok(dashboardService.getInventoryAnalytics());
    }

    @GetMapping("/inventory/low-stock")
    public ResponseEntity<List<LowStockItemResponse>> getLowStockItems() {
        return ResponseEntity.ok(dashboardService.getLowStockItems());
    }

    @GetMapping("/recent-activity")
    public ResponseEntity<List<RecentActivityResponse>> getRecentActivity(
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(dashboardService.getRecentActivity(limit));
    }
}
