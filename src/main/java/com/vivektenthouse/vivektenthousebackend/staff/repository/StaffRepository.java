package com.vivektenthouse.vivektenthousebackend.staff.repository;

import com.vivektenthouse.vivektenthousebackend.staff.entity.Staff;
import com.vivektenthouse.vivektenthousebackend.staff.enums.EmploymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface StaffRepository extends JpaRepository<Staff, Long> {

    List<Staff> findAllByOrderByFullNameAscIdAsc();

    Optional<Staff> findByEmployeeCodeIgnoreCase(String employeeCode);

    Optional<Staff> findByPhone(String phone);

    List<Staff> findByFullNameContainingIgnoreCaseOrderByFullNameAscIdAsc(String fullName);

    List<Staff> findByDesignationIgnoreCaseOrderByFullNameAscIdAsc(String designation);

    List<Staff> findByEmploymentStatusOrderByFullNameAscIdAsc(EmploymentStatus employmentStatus);

    boolean existsByEmployeeCodeIgnoreCase(String employeeCode);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhone(String phone);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    long countByEmploymentStatus(EmploymentStatus employmentStatus);

    @Query("SELECT SUM(s.salary) FROM Staff s WHERE s.salary IS NOT NULL")
    BigDecimal sumSalary();
}
