package com.vivektenthouse.vivektenthousebackend.staff.dto;

import com.vivektenthouse.vivektenthousebackend.staff.enums.EmploymentStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public class StaffRequest {

    @NotBlank(message = "employeeCode is required")
    @Size(max = 30, message = "employeeCode must not exceed 30 characters")
    @Pattern(
            regexp = "^[A-Za-z0-9_-]+$",
            message = "employeeCode may contain letters, digits, underscore and hyphen only"
    )
    private String employeeCode;

    @NotBlank(message = "fullName is required")
    @Size(max = 150, message = "fullName must not exceed 150 characters")
    private String fullName;

    @NotBlank(message = "phone is required")
    @Size(max = 15, message = "phone must not exceed 15 characters")
    @Pattern(
            regexp = "^\\+?[0-9]{10,14}$",
            message = "phone must contain 10 to 14 digits, optionally prefixed with +"
    )
    private String phone;

    @Email(message = "email must be valid")
    @Size(max = 150, message = "email must not exceed 150 characters")
    private String email;

    @Size(max = 5000, message = "address must not exceed 5000 characters")
    private String address;

    @NotBlank(message = "designation is required")
    @Size(max = 100, message = "designation must not exceed 100 characters")
    private String designation;

    @NotNull(message = "joiningDate is required")
    @PastOrPresent(message = "joiningDate cannot be in the future")
    private LocalDate joiningDate;

    private EmploymentStatus employmentStatus;

    @DecimalMin(value = "0.00", message = "salary must not be negative")
    @Digits(integer = 8, fraction = 2, message = "salary must have at most 8 integer digits and 2 decimals")
    private BigDecimal salary;

    public StaffRequest() {
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }

    public EmploymentStatus getEmploymentStatus() {
        return employmentStatus;
    }

    public void setEmploymentStatus(EmploymentStatus employmentStatus) {
        this.employmentStatus = employmentStatus;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }
}
