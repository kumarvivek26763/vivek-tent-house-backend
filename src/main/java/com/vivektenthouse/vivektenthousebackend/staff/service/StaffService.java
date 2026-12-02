package com.vivektenthouse.vivektenthousebackend.staff.service;

import com.vivektenthouse.vivektenthousebackend.staff.dto.StaffRequest;
import com.vivektenthouse.vivektenthousebackend.staff.dto.StaffResponse;
import com.vivektenthouse.vivektenthousebackend.staff.dto.StaffSummaryResponse;
import com.vivektenthouse.vivektenthousebackend.staff.dto.StaffUpdateRequest;
import com.vivektenthouse.vivektenthousebackend.staff.entity.Staff;
import com.vivektenthouse.vivektenthousebackend.staff.enums.EmploymentStatus;
import com.vivektenthouse.vivektenthousebackend.staff.exception.DuplicateStaffException;
import com.vivektenthouse.vivektenthousebackend.staff.exception.InvalidStaffRequestException;
import com.vivektenthouse.vivektenthousebackend.staff.exception.StaffDeletionConflictException;
import com.vivektenthouse.vivektenthousebackend.staff.repository.StaffRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
public class StaffService {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    private final StaffRepository staffRepository;

    public StaffService(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    @Transactional
    public StaffResponse createStaff(StaffRequest request) {
        validateJoiningDate(request.getJoiningDate());
        validateSalary(request.getSalary());

        String employeeCode = request.getEmployeeCode().trim();
        String phone = request.getPhone().trim();
        String email = normalizeEmail(request.getEmail());

        if (staffRepository.existsByEmployeeCodeIgnoreCase(employeeCode)) {
            throw new DuplicateStaffException("Employee code already exists: " + employeeCode);
        }
        if (staffRepository.existsByPhone(phone)) {
            throw new DuplicateStaffException("Phone number already exists: " + phone);
        }
        if (email != null && staffRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateStaffException("Email already exists: " + email);
        }

        Staff staff = new Staff();
        staff.setEmployeeCode(employeeCode);
        staff.setFullName(request.getFullName().trim());
        staff.setPhone(phone);
        staff.setEmail(email);
        staff.setAddress(trimToNull(request.getAddress()));
        staff.setDesignation(request.getDesignation().trim());
        staff.setJoiningDate(request.getJoiningDate());
        staff.setSalary(request.getSalary());
        staff.setEmploymentStatus(request.getEmploymentStatus() == null
                ? EmploymentStatus.ACTIVE
                : request.getEmploymentStatus());

        Staff saved = staffRepository.saveAndFlush(staff);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public StaffResponse getStaffById(Long id) {
        return toResponse(findStaff(id));
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> getAllStaff() {
        return staffRepository.findAllByOrderByFullNameAscIdAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> searchStaffByName(String name) {
        String searchTerm = trimToNull(name);
        if (searchTerm == null) {
            throw new InvalidStaffRequestException("name must not be blank");
        }
        return staffRepository.findByFullNameContainingIgnoreCaseOrderByFullNameAscIdAsc(searchTerm).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> getStaffByDesignation(String designation) {
        String searchTerm = trimToNull(designation);
        if (searchTerm == null) {
            throw new InvalidStaffRequestException("designation must not be blank");
        }
        return staffRepository.findByDesignationIgnoreCaseOrderByFullNameAscIdAsc(searchTerm).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> getStaffByStatus(EmploymentStatus employmentStatus) {
        if (employmentStatus == null) {
            throw new InvalidStaffRequestException("employmentStatus must not be null");
        }
        return staffRepository.findByEmploymentStatusOrderByFullNameAscIdAsc(employmentStatus).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public StaffResponse updateStaff(Long id, StaffUpdateRequest request) {
        Staff staff = findStaff(id);
        validateJoiningDate(request.getJoiningDate());
        validateSalary(request.getSalary());

        String phone = request.getPhone().trim();
        String email = normalizeEmail(request.getEmail());

        if (!phone.equals(staff.getPhone()) && staffRepository.existsByPhoneAndIdNot(phone, id)) {
            throw new DuplicateStaffException("Phone number already exists: " + phone);
        }
        if (email != null
                && !email.equalsIgnoreCase(staff.getEmail())
                && staffRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateStaffException("Email already exists: " + email);
        }

        staff.setFullName(request.getFullName().trim());
        staff.setPhone(phone);
        staff.setEmail(email);
        staff.setAddress(trimToNull(request.getAddress()));
        staff.setDesignation(request.getDesignation().trim());
        staff.setJoiningDate(request.getJoiningDate());
        staff.setSalary(request.getSalary());
        if (request.getEmploymentStatus() != null) {
            staff.setEmploymentStatus(request.getEmploymentStatus());
        }

        Staff saved = staffRepository.saveAndFlush(staff);
        return toResponse(saved);
    }

    @Transactional
    public StaffResponse updateStaffStatus(Long id, EmploymentStatus employmentStatus) {
        if (employmentStatus == null) {
            throw new InvalidStaffRequestException("status must not be null");
        }

        Staff staff = findStaff(id);
        staff.setEmploymentStatus(employmentStatus);
        Staff saved = staffRepository.saveAndFlush(staff);
        return toResponse(saved);
    }

    @Transactional
    public void deleteStaff(Long id) {
        Staff staff = findStaff(id);
        if (staff.getEmploymentStatus() == EmploymentStatus.ACTIVE) {
            throw new StaffDeletionConflictException(
                    "Cannot delete an active employee; deactivate the employee first");
        }
        staffRepository.delete(staff);
        staffRepository.flush();
    }

    @Transactional(readOnly = true)
    public StaffSummaryResponse getStaffSummary() {
        long totalStaff = staffRepository.count();
        long activeStaff = staffRepository.countByEmploymentStatus(EmploymentStatus.ACTIVE);
        long inactiveStaff = staffRepository.countByEmploymentStatus(EmploymentStatus.INACTIVE);
        long terminatedStaff = staffRepository.countByEmploymentStatus(EmploymentStatus.TERMINATED);

        BigDecimal totalSalary = null;
        if (isAdmin()) {
            totalSalary = staffRepository.sumSalary();
            if (totalSalary == null) {
                totalSalary = BigDecimal.ZERO;
            }
        }

        return new StaffSummaryResponse(
                totalStaff,
                activeStaff,
                inactiveStaff,
                terminatedStaff,
                totalSalary
        );
    }

    private Staff findStaff(Long id) {
        return staffRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Staff not found with id: " + id));
    }

    private StaffResponse toResponse(Staff staff) {
        BigDecimal salary = isAdmin() ? staff.getSalary() : null;
        return new StaffResponse(
                staff.getId(),
                staff.getEmployeeCode(),
                staff.getFullName(),
                staff.getPhone(),
                staff.getEmail(),
                staff.getAddress(),
                staff.getDesignation(),
                staff.getJoiningDate(),
                staff.getEmploymentStatus(),
                salary,
                staff.getCreatedAt(),
                staff.getUpdatedAt()
        );
    }

    private boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> ROLE_ADMIN.equals(authority.getAuthority()));
    }

    private void validateJoiningDate(LocalDate joiningDate) {
        if (joiningDate == null) {
            throw new InvalidStaffRequestException("joiningDate is required");
        }
        if (joiningDate.isAfter(LocalDate.now())) {
            throw new InvalidStaffRequestException("joiningDate cannot be in the future");
        }
    }

    private void validateSalary(BigDecimal salary) {
        if (salary != null && salary.signum() < 0) {
            throw new InvalidStaffRequestException("salary must not be negative");
        }
    }

    private String normalizeEmail(String email) {
        String normalized = trimToNull(email);
        return normalized == null ? null : normalized.toLowerCase(Locale.ROOT);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
