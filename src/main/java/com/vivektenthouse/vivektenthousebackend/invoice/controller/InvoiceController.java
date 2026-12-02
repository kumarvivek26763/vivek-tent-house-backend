package com.vivektenthouse.vivektenthousebackend.invoice.controller;

import com.vivektenthouse.vivektenthousebackend.invoice.dto.InvoiceFromBookingRequest;
import com.vivektenthouse.vivektenthousebackend.invoice.dto.InvoiceRequest;
import com.vivektenthouse.vivektenthousebackend.invoice.dto.InvoiceResponse;
import com.vivektenthouse.vivektenthousebackend.invoice.dto.InvoiceSummaryResponse;
import com.vivektenthouse.vivektenthousebackend.invoice.entity.InvoiceStatus;
import com.vivektenthouse.vivektenthousebackend.invoice.service.InvoiceService;
import com.vivektenthouse.vivektenthousebackend.invoice.util.InvoicePdfResult;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/api/v1/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @PostMapping
    public ResponseEntity<InvoiceResponse> createInvoice(@Valid @RequestBody InvoiceRequest request) {
        InvoiceResponse createdInvoice = invoiceService.createInvoice(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdInvoice);
    }

    @PostMapping("/from-booking/{bookingId}")
    public ResponseEntity<InvoiceResponse> generateInvoiceFromBooking(
            @PathVariable Long bookingId,
            @Valid @RequestBody(required = false) InvoiceFromBookingRequest request) {
        InvoiceResponse createdInvoice = invoiceService.generateInvoiceFromBooking(bookingId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdInvoice);
    }

    @GetMapping
    public ResponseEntity<Page<InvoiceResponse>> getAllInvoices(
            @PageableDefault(size = 20, sort = "invoiceDate") Pageable pageable) {
        return ResponseEntity.ok(invoiceService.getAllInvoices(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvoiceResponse> getInvoiceById(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.getInvoiceById(id));
    }

    @GetMapping("/number/{invoiceNumber}")
    public ResponseEntity<InvoiceResponse> getInvoiceByNumber(@PathVariable String invoiceNumber) {
        return ResponseEntity.ok(invoiceService.getInvoiceByNumber(invoiceNumber));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<Page<InvoiceResponse>> getInvoicesByCustomer(
            @PathVariable Long customerId,
            @PageableDefault(size = 20, sort = "invoiceDate") Pageable pageable) {
        return ResponseEntity.ok(invoiceService.getInvoicesByCustomer(customerId, pageable));
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<InvoiceResponse> getInvoiceByBooking(@PathVariable Long bookingId) {
        return ResponseEntity.ok(invoiceService.getInvoiceByBooking(bookingId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<Page<InvoiceResponse>> getInvoicesByStatus(
            @PathVariable InvoiceStatus status,
            @PageableDefault(size = 20, sort = "invoiceDate") Pageable pageable) {
        return ResponseEntity.ok(invoiceService.getInvoicesByStatus(status, pageable));
    }

    @GetMapping("/date-range")
    public ResponseEntity<Page<InvoiceResponse>> getInvoicesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @PageableDefault(size = 20, sort = "invoiceDate") Pageable pageable) {
        return ResponseEntity.ok(invoiceService.getInvoicesByDateRange(startDate, endDate, pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InvoiceResponse> updateInvoice(@PathVariable Long id,
                                                         @Valid @RequestBody InvoiceRequest request) {
        return ResponseEntity.ok(invoiceService.updateInvoice(id, request));
    }

    @PatchMapping("/{id}/issue")
    public ResponseEntity<InvoiceResponse> issueInvoice(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.issueInvoice(id));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<InvoiceResponse> cancelInvoice(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.cancelInvoice(id));
    }

    @PatchMapping("/{id}/payment-status")
    public ResponseEntity<InvoiceResponse> updateInvoicePaymentStatus(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.updateInvoicePaymentStatus(id));
    }

    @GetMapping("/outstanding")
    public ResponseEntity<List<InvoiceResponse>> getOutstandingInvoices() {
        return ResponseEntity.ok(invoiceService.getOutstandingInvoices());
    }

    @GetMapping("/summary")
    public ResponseEntity<InvoiceSummaryResponse> getInvoiceSummary() {
        return ResponseEntity.ok(invoiceService.getInvoiceSummary());
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadInvoicePdf(@PathVariable Long id) {
        InvoicePdfResult pdf = invoiceService.generateInvoicePdf(id);
        ContentDisposition contentDisposition = ContentDisposition.attachment()
                .filename(pdf.getFileName())
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store, no-cache, must-revalidate")
                .contentLength(pdf.getContent().length)
                .body(pdf.getContent());
    }
}
