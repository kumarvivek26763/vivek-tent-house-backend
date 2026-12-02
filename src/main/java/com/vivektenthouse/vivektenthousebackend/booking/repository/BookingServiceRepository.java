package com.vivektenthouse.vivektenthousebackend.booking.repository;

import com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingServiceRepository extends JpaRepository<BookingService, Long> {
}
