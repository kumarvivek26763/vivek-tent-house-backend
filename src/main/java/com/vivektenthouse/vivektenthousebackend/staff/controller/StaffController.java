package com.vivektenthouse.vivektenthousebackend.staff.controller;

import com.vivektenthouse.vivektenthousebackend.staff.dto.StaffRequest;
import com.vivektenthouse.vivektenthousebackend.staff.dto.StaffResponse;
import com.vivektenthouse.vivektenthousebackend.staff.dto.StaffStatusUpdateRequest;
import com.vivektenthouse.vivektenthousebackend.staff.dto.StaffSummaryResponse;
import com.vivektenthouse.vivektenthousebackend.staff.dto.StaffUpdateRequest;
import com.vivektenthouse.vivektenthousebackend.staff.enums.EmploymentStatus;
import com.vivektenthouse.vivektenthousebackend.staff.service.StaffService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/staff")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StaffResponse createStaff(@Valid @RequestBody StaffRequest request) {
        return staffService.createStaff(request);
    }

    @GetMapping
    public List<StaffResponse> getAllStaff() {
        return staffService.getAllStaff();
    }

    @GetMapping("/search")
    public List<StaffResponse> searchStaffByName(@RequestParam("name") String name) {
        return staffService.searchStaffByName(name);
    }

    @GetMapping("/designation/{designation}")
    public List<StaffResponse> getStaffByDesignation(@PathVariable String designation) {
        return staffService.getStaffByDesignation(designation);
    }

    @GetMapping("/status/{status}")
    public List<StaffResponse> getStaffByStatus(@PathVariable EmploymentStatus status) {
        return staffService.getStaffByStatus(status);
    }

    @GetMapping("/summary")
    public StaffSummaryResponse getStaffSummary() {
        return staffService.getStaffSummary();
    }

    @GetMapping("/{id}")
    public StaffResponse getStaffById(@PathVariable Long id) {
        return staffService.getStaffById(id);
    }

    @PutMapping("/{id}")
    public StaffResponse updateStaff(@PathVariable Long id, @Valid @RequestBody StaffUpdateRequest request) {
        return staffService.updateStaff(id, request);
    }

    @PatchMapping("/{id}/status")
    public StaffResponse updateStaffStatus(@PathVariable Long id,
                                           @Valid @RequestBody StaffStatusUpdateRequest request) {
        return staffService.updateStaffStatus(id, request.getStatus());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStaff(@PathVariable Long id) {
        staffService.deleteStaff(id);
    }
}
