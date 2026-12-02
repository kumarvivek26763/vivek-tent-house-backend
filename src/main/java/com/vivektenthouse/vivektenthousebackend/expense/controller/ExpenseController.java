package com.vivektenthouse.vivektenthousebackend.expense.controller;

import com.vivektenthouse.vivektenthousebackend.expense.dto.ExpenseDailySummaryResponse;
import com.vivektenthouse.vivektenthousebackend.expense.dto.ExpenseMonthlySummaryResponse;
import com.vivektenthouse.vivektenthousebackend.expense.dto.ExpenseRequest;
import com.vivektenthouse.vivektenthousebackend.expense.dto.ExpenseResponse;
import com.vivektenthouse.vivektenthousebackend.expense.dto.ExpenseStatusUpdateRequest;
import com.vivektenthouse.vivektenthousebackend.expense.dto.ExpenseSummaryResponse;
import com.vivektenthouse.vivektenthousebackend.expense.dto.ExpenseUpdateRequest;
import com.vivektenthouse.vivektenthousebackend.expense.dto.ExpenseYearlySummaryResponse;
import com.vivektenthouse.vivektenthousebackend.expense.enums.ExpenseCategory;
import com.vivektenthouse.vivektenthousebackend.expense.enums.ExpenseStatus;
import com.vivektenthouse.vivektenthousebackend.expense.enums.PaymentMethod;
import com.vivektenthouse.vivektenthousebackend.expense.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    public ResponseEntity<ExpenseResponse> createExpense(@Valid @RequestBody ExpenseRequest request) {
        ExpenseResponse createdExpense = expenseService.createExpense(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdExpense);
    }

    @GetMapping
    public ResponseEntity<List<ExpenseResponse>> getAllExpenses() {
        return ResponseEntity.ok(expenseService.getAllExpenses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseResponse> getExpenseById(@PathVariable Long id) {
        return ResponseEntity.ok(expenseService.getExpenseById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseResponse> updateExpense(@PathVariable Long id,
                                                         @Valid @RequestBody ExpenseUpdateRequest request) {
        return ResponseEntity.ok(expenseService.updateExpense(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<ExpenseResponse>> getExpensesByCategory(
            @PathVariable ExpenseCategory category) {
        return ResponseEntity.ok(expenseService.getExpensesByCategory(category));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ExpenseResponse>> getExpensesByStatus(
            @PathVariable ExpenseStatus status) {
        return ResponseEntity.ok(expenseService.getExpensesByStatus(status));
    }

    @GetMapping("/payment-method/{paymentMethod}")
    public ResponseEntity<List<ExpenseResponse>> getExpensesByPaymentMethod(
            @PathVariable PaymentMethod paymentMethod) {
        return ResponseEntity.ok(expenseService.getExpensesByPaymentMethod(paymentMethod));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<ExpenseResponse>> getExpensesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(expenseService.getExpensesByDateRange(startDate, endDate));
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<List<ExpenseResponse>> getExpensesByBooking(@PathVariable Long bookingId) {
        return ResponseEntity.ok(expenseService.getExpensesByBooking(bookingId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ExpenseResponse> updateExpenseStatus(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseStatusUpdateRequest request) {
        return ResponseEntity.ok(expenseService.updateExpenseStatus(id, request.getStatus()));
    }

    @GetMapping("/summary")
    public ResponseEntity<ExpenseSummaryResponse> getExpenseSummary() {
        return ResponseEntity.ok(expenseService.getExpenseSummary());
    }

    @GetMapping("/summary/daily")
    public ResponseEntity<List<ExpenseDailySummaryResponse>> getDailyExpenseSummary() {
        return ResponseEntity.ok(expenseService.getDailyExpenseSummary());
    }

    @GetMapping("/summary/monthly")
    public ResponseEntity<List<ExpenseMonthlySummaryResponse>> getMonthlyExpenseSummary() {
        return ResponseEntity.ok(expenseService.getMonthlyExpenseSummary());
    }

    @GetMapping("/summary/yearly")
    public ResponseEntity<List<ExpenseYearlySummaryResponse>> getYearlyExpenseSummary() {
        return ResponseEntity.ok(expenseService.getYearlyExpenseSummary());
    }
}
