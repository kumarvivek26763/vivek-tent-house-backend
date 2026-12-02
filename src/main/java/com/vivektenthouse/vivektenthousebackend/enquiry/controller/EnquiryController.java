package com.vivektenthouse.vivektenthousebackend.enquiry.controller;

import com.vivektenthouse.vivektenthousebackend.enquiry.dto.EnquiryRequest;
import com.vivektenthouse.vivektenthousebackend.enquiry.dto.EnquiryResponse;
import com.vivektenthouse.vivektenthousebackend.enquiry.dto.EnquiryStatusRequest;
import com.vivektenthouse.vivektenthousebackend.enquiry.service.EnquiryService;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/enquiries")
public class EnquiryController {

    private final EnquiryService enquiryService;

    public EnquiryController(EnquiryService enquiryService) {
        this.enquiryService = enquiryService;
    }

    @PostMapping
    public ResponseEntity<EnquiryResponse> createEnquiry(@Valid @RequestBody EnquiryRequest request) {
        EnquiryResponse createdEnquiry = enquiryService.createEnquiry(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdEnquiry);
    }

    @GetMapping
    public ResponseEntity<List<EnquiryResponse>> getAllEnquiries() {
        return ResponseEntity.ok(enquiryService.getAllEnquiries());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EnquiryResponse> getEnquiryById(@PathVariable Long id) {
        return ResponseEntity.ok(enquiryService.getEnquiryById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EnquiryResponse> updateEnquiry(@PathVariable Long id,
                                                         @Valid @RequestBody EnquiryRequest request) {
        return ResponseEntity.ok(enquiryService.updateEnquiry(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<EnquiryResponse> updateEnquiryStatus(@PathVariable Long id,
                                                               @Valid @RequestBody EnquiryStatusRequest request) {
        return ResponseEntity.ok(enquiryService.updateEnquiryStatus(id, request.getStatus()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnquiry(@PathVariable Long id) {
        enquiryService.deleteEnquiry(id);
        return ResponseEntity.noContent().build();
    }
}
