package com.vivektenthouse.vivektenthousebackend.enquiry.repository;

import com.vivektenthouse.vivektenthousebackend.enquiry.entity.Enquiry;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnquiryRepository extends JpaRepository<Enquiry, Long> {

    @Override
    @EntityGraph(attributePaths = "services")
    List<Enquiry> findAll();

    @Override
    @EntityGraph(attributePaths = "services")
    Optional<Enquiry> findById(Long id);
}
