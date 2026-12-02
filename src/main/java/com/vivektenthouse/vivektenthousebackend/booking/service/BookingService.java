package com.vivektenthouse.vivektenthousebackend.booking.service;

import com.vivektenthouse.vivektenthousebackend.booking.dto.BookingFromEnquiryRequest;
import com.vivektenthouse.vivektenthousebackend.booking.dto.BookingRequest;
import com.vivektenthouse.vivektenthousebackend.booking.dto.BookingResponse;
import com.vivektenthouse.vivektenthousebackend.booking.dto.BookingServiceRequest;
import com.vivektenthouse.vivektenthousebackend.booking.dto.BookingServiceResponse;
import com.vivektenthouse.vivektenthousebackend.booking.entity.Booking;
import com.vivektenthouse.vivektenthousebackend.booking.entity.BookingStatus;
import com.vivektenthouse.vivektenthousebackend.booking.exception.BookingConflictException;
import com.vivektenthouse.vivektenthousebackend.booking.exception.InvalidBookingRequestException;
import com.vivektenthouse.vivektenthousebackend.booking.repository.BookingRepository;
import com.vivektenthouse.vivektenthousebackend.customer.entity.Customer;
import com.vivektenthouse.vivektenthousebackend.customer.repository.CustomerRepository;
import com.vivektenthouse.vivektenthousebackend.enquiry.entity.Enquiry;
import com.vivektenthouse.vivektenthousebackend.enquiry.entity.EnquiryStatus;
import com.vivektenthouse.vivektenthousebackend.enquiry.repository.EnquiryRepository;
import com.vivektenthouse.vivektenthousebackend.servicecatalog.entity.Service;
import com.vivektenthouse.vivektenthousebackend.servicecatalog.repository.ServiceRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class BookingService {

    private static final Map<BookingStatus, Set<BookingStatus>> ALLOWED_TRANSITIONS = Map.of(
            BookingStatus.PENDING, EnumSet.of(BookingStatus.CONFIRMED, BookingStatus.CANCELLED),
            BookingStatus.CONFIRMED, EnumSet.of(BookingStatus.COMPLETED, BookingStatus.CANCELLED),
            BookingStatus.CANCELLED, EnumSet.noneOf(BookingStatus.class),
            BookingStatus.COMPLETED, EnumSet.noneOf(BookingStatus.class)
    );

    private static final Set<EnquiryStatus> CONVERTIBLE_ENQUIRY_STATUSES = EnumSet.of(
            EnquiryStatus.CONTACTED,
            EnquiryStatus.QUOTATION_SENT,
            EnquiryStatus.CONFIRMED
    );

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final ServiceRepository serviceRepository;
    private final EnquiryRepository enquiryRepository;

    public BookingService(BookingRepository bookingRepository,
                          CustomerRepository customerRepository,
                          ServiceRepository serviceRepository,
                          EnquiryRepository enquiryRepository) {
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.serviceRepository = serviceRepository;
        this.enquiryRepository = enquiryRepository;
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        Customer customer = resolveCustomer(request.getCustomerId());
        List<com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService> items =
                buildBookingServices(request.getServices());

        Booking booking = new Booking();
        booking.setBookingNumber(generateBookingNumber());
        booking.setCustomer(customer);
        booking.setEventType(request.getEventType());
        booking.setEventDate(request.getEventDate());
        booking.setEventLocation(request.getEventLocation());
        booking.setNotes(request.getNotes());
        booking.setStatus(BookingStatus.PENDING);
        attachBookingServices(booking, items);
        booking.setTotalAmount(calculateTotal(items));

        Booking savedBooking = bookingRepository.save(booking);
        return toResponse(savedBooking);
    }

    @Transactional
    public BookingResponse createBookingFromEnquiry(Long enquiryId, BookingFromEnquiryRequest request) {
        Enquiry enquiry = enquiryRepository.findById(enquiryId)
                .orElseThrow(() -> new EntityNotFoundException("Enquiry not found with id: " + enquiryId));

        if (bookingRepository.existsByEnquiryId(enquiryId)) {
            throw new BookingConflictException("A booking already exists for enquiry id: " + enquiryId);
        }

        if (!CONVERTIBLE_ENQUIRY_STATUSES.contains(enquiry.getStatus())) {
            throw new BookingConflictException(
                    "Enquiry " + enquiryId + " cannot be converted from status " + enquiry.getStatus()
            );
        }

        Customer customer = enquiry.getCustomer();
        if (customer == null) {
            throw new InvalidBookingRequestException(
                    "Enquiry " + enquiryId + " is not linked to a customer; link a customer before converting"
            );
        }

        List<BookingServiceRequest> requestedServices = request == null ? null : request.getServices();
        List<com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService> items =
                buildBookingServicesFromEnquiry(enquiry, requestedServices);

        Booking booking = new Booking();
        booking.setBookingNumber(generateBookingNumber());
        booking.setEnquiry(enquiry);
        booking.setCustomer(customer);
        booking.setEventType(enquiry.getEventType());
        booking.setEventDate(enquiry.getEventDate());
        booking.setEventLocation(enquiry.getEventLocation());
        booking.setNotes(resolveNotes(request, enquiry));
        booking.setStatus(BookingStatus.CONFIRMED);
        attachBookingServices(booking, items);
        booking.setTotalAmount(calculateTotal(items));

        enquiry.setStatus(EnquiryStatus.CONFIRMED);
        enquiryRepository.save(enquiry);

        Booking savedBooking = bookingRepository.save(booking);
        return toResponse(savedBooking);
    }

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public BookingResponse getBookingById(Long id) {
        return toResponse(findBooking(id));
    }

    public BookingResponse getBookingByNumber(String bookingNumber) {
        Booking booking = bookingRepository.findByBookingNumber(bookingNumber)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with number: " + bookingNumber));
        return toResponse(booking);
    }

    @Transactional
    public BookingResponse updateBooking(Long id, BookingRequest request) {
        Booking booking = findBooking(id);

        if (booking.getStatus() == BookingStatus.CANCELLED || booking.getStatus() == BookingStatus.COMPLETED) {
            throw new BookingConflictException("Cannot update a " + booking.getStatus() + " booking");
        }

        Customer customer = resolveCustomer(request.getCustomerId());
        List<com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService> items =
                buildBookingServices(request.getServices());

        booking.setCustomer(customer);
        booking.setEventType(request.getEventType());
        booking.setEventDate(request.getEventDate());
        booking.setEventLocation(request.getEventLocation());
        booking.setNotes(request.getNotes());
        replaceBookingServices(booking, items);
        booking.setTotalAmount(calculateTotal(items));

        Booking updatedBooking = bookingRepository.save(booking);
        return toResponse(updatedBooking);
    }

    @Transactional
    public BookingResponse updateBookingStatus(Long id, BookingStatus newStatus) {
        Booking booking = findBooking(id);
        BookingStatus currentStatus = booking.getStatus();

        if (currentStatus != newStatus) {
            Set<BookingStatus> allowedStatuses = ALLOWED_TRANSITIONS.get(currentStatus);
            if (allowedStatuses == null || !allowedStatuses.contains(newStatus)) {
                throw new BookingConflictException(
                        "Invalid status transition from " + currentStatus + " to " + newStatus
                );
            }
            booking.setStatus(newStatus);
        }

        Booking updatedBooking = bookingRepository.save(booking);
        return toResponse(updatedBooking);
    }

    @Transactional
    public BookingResponse cancelBooking(Long id) {
        return updateBookingStatus(id, BookingStatus.CANCELLED);
    }

    @Transactional
    public BookingResponse completeBooking(Long id) {
        return updateBookingStatus(id, BookingStatus.COMPLETED);
    }

    @Transactional
    public void deleteBooking(Long id) {
        Booking booking = findBooking(id);
        if (booking.getStatus() != BookingStatus.CANCELLED) {
            throw new BookingConflictException("Only cancelled bookings can be deleted");
        }
        bookingRepository.delete(booking);
    }

    private Booking findBooking(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with id: " + id));
    }

    private Customer resolveCustomer(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found with id: " + customerId));
    }

    private List<com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService> buildBookingServices(
            List<BookingServiceRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new InvalidBookingRequestException("At least one service is required");
        }

        List<com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService> items = new ArrayList<>();
        Set<Long> seenServiceIds = new HashSet<>();

        for (BookingServiceRequest request : requests) {
            if (request == null || request.getServiceId() == null) {
                throw new InvalidBookingRequestException("serviceId is required for every booking service");
            }
            if (!seenServiceIds.add(request.getServiceId())) {
                throw new InvalidBookingRequestException("Duplicate service id: " + request.getServiceId());
            }

            Service service = serviceRepository.findById(request.getServiceId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Service not found with id: " + request.getServiceId()));
            items.add(buildBookingServiceItem(service, request));
        }

        return items;
    }

    private List<com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService>
    buildBookingServicesFromEnquiry(Enquiry enquiry, List<BookingServiceRequest> requests) {
        Map<Long, Service> enquiryServices = enquiry.getServices()
                .stream()
                .collect(Collectors.toMap(
                        Service::getId,
                        Function.identity(),
                        (first, second) -> first,
                        LinkedHashMap::new
                ));

        if (enquiryServices.isEmpty()) {
            throw new InvalidBookingRequestException(
                    "Enquiry " + enquiry.getId() + " does not contain any services"
            );
        }

        List<BookingServiceRequest> effectiveRequests = requests;
        if (effectiveRequests == null || effectiveRequests.isEmpty()) {
            effectiveRequests = enquiryServices.values()
                    .stream()
                    .map(service -> {
                        BookingServiceRequest request = new BookingServiceRequest();
                        request.setServiceId(service.getId());
                        request.setQuantity(1);
                        return request;
                    })
                    .toList();
        }

        List<com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService> items = new ArrayList<>();
        Set<Long> seenServiceIds = new HashSet<>();

        for (BookingServiceRequest request : effectiveRequests) {
            if (request == null || request.getServiceId() == null) {
                throw new InvalidBookingRequestException("serviceId is required for every booking service");
            }

            Service service = enquiryServices.get(request.getServiceId());
            if (service == null) {
                throw new InvalidBookingRequestException(
                        "Service id " + request.getServiceId() + " is not part of enquiry " + enquiry.getId()
                );
            }
            if (!seenServiceIds.add(service.getId())) {
                throw new InvalidBookingRequestException("Duplicate service id: " + service.getId());
            }

            items.add(buildBookingServiceItem(service, request));
        }

        return items;
    }

    private com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService buildBookingServiceItem(
            Service service, BookingServiceRequest request) {
        if (request.getQuantity() == null || request.getQuantity() < 1) {
            throw new InvalidBookingRequestException(
                    "quantity must be at least 1 for service id: " + service.getId()
            );
        }

        BigDecimal agreedPrice = request.getAgreedPrice() != null
                ? request.getAgreedPrice()
                : service.getBasePrice();

        if (agreedPrice == null || agreedPrice.signum() < 0) {
            throw new InvalidBookingRequestException("Invalid agreed price for service id: " + service.getId());
        }

        BigDecimal normalizedPrice = agreedPrice.setScale(2, RoundingMode.HALF_UP);
        BigDecimal subtotal = normalizedPrice
                .multiply(BigDecimal.valueOf(request.getQuantity()))
                .setScale(2, RoundingMode.HALF_UP);

        com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService item =
                new com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService();
        item.setService(service);
        item.setAgreedPrice(normalizedPrice);
        item.setQuantity(request.getQuantity());
        item.setSubtotal(subtotal);
        return item;
    }

    private void attachBookingServices(
            Booking booking,
            List<com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService> items) {
        for (com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService item : items) {
            booking.addBookingService(item);
        }
    }

    private void replaceBookingServices(
            Booking booking,
            List<com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService> newItems) {
        Map<Long, com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService> existingByServiceId =
                booking.getBookingServices()
                        .stream()
                        .collect(Collectors.toMap(
                                item -> item.getService().getId(),
                                Function.identity(),
                                (first, second) -> first,
                                LinkedHashMap::new
                        ));

        Set<Long> requestedServiceIds = newItems
                .stream()
                .map(item -> item.getService().getId())
                .collect(Collectors.toSet());

        booking.getBookingServices()
                .removeIf(item -> !requestedServiceIds.contains(item.getService().getId()));

        for (com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService newItem : newItems) {
            com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService existingItem =
                    existingByServiceId.get(newItem.getService().getId());

            if (existingItem != null) {
                existingItem.setAgreedPrice(newItem.getAgreedPrice());
                existingItem.setQuantity(newItem.getQuantity());
                existingItem.setSubtotal(newItem.getSubtotal());
            } else {
                booking.addBookingService(newItem);
            }
        }
    }

    private BigDecimal calculateTotal(
            List<com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService> items) {
        return items.stream()
                .map(com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private String resolveNotes(BookingFromEnquiryRequest request, Enquiry enquiry) {
        if (request != null && request.getNotes() != null && !request.getNotes().isBlank()) {
            return request.getNotes();
        }
        return enquiry.getMessage();
    }

    private String generateBookingNumber() {
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String randomPart = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 8)
                .toUpperCase(Locale.ROOT);
        return "VTH-" + datePart + "-" + randomPart;
    }

    private BookingResponse toResponse(Booking booking) {
        Customer customer = booking.getCustomer();
        Enquiry enquiry = booking.getEnquiry();

        List<BookingServiceResponse> services = booking.getBookingServices()
                .stream()
                .map(this::toBookingServiceResponse)
                .toList();

        return new BookingResponse(
                booking.getId(),
                booking.getBookingNumber(),
                enquiry == null ? null : enquiry.getId(),
                customer == null ? null : customer.getId(),
                customer == null ? null : customer.getName(),
                customer == null ? null : customer.getPhone(),
                customer == null ? null : customer.getEmail(),
                booking.getEventType(),
                booking.getEventDate(),
                booking.getEventLocation(),
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getNotes(),
                services,
                booking.getCreatedAt(),
                booking.getUpdatedAt()
        );
    }

    private BookingServiceResponse toBookingServiceResponse(
            com.vivektenthouse.vivektenthousebackend.booking.entity.BookingService item) {
        Service service = item.getService();
        return new BookingServiceResponse(
                item.getId(),
                service.getId(),
                service.getName(),
                service.getCategory(),
                item.getAgreedPrice(),
                item.getQuantity(),
                item.getSubtotal()
        );
    }
}
