package com.vivektenthouse.vivektenthousebackend.booking.repository;

import com.vivektenthouse.vivektenthousebackend.booking.entity.Booking;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Override
    @EntityGraph(attributePaths = {"customer", "enquiry", "bookingServices", "bookingServices.service"})
    List<Booking> findAll();

    @Override
    @EntityGraph(attributePaths = {"customer", "enquiry", "bookingServices", "bookingServices.service"})
    Optional<Booking> findById(Long id);

    @EntityGraph(attributePaths = {"customer", "enquiry", "bookingServices", "bookingServices.service"})
    Optional<Booking> findByBookingNumber(String bookingNumber);

    boolean existsByEnquiryId(Long enquiryId);
}
