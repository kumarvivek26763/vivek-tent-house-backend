package com.vivektenthouse.vivektenthousebackend.enquiry.service;

import com.vivektenthouse.vivektenthousebackend.customer.entity.Customer;
import com.vivektenthouse.vivektenthousebackend.customer.repository.CustomerRepository;
import com.vivektenthouse.vivektenthousebackend.enquiry.dto.EnquiryRequest;
import com.vivektenthouse.vivektenthousebackend.enquiry.dto.EnquiryResponse;
import com.vivektenthouse.vivektenthousebackend.enquiry.entity.Enquiry;
import com.vivektenthouse.vivektenthousebackend.enquiry.entity.EnquiryStatus;
import com.vivektenthouse.vivektenthousebackend.enquiry.exception.InvalidEnquiryStatusTransitionException;
import com.vivektenthouse.vivektenthousebackend.enquiry.repository.EnquiryRepository;
import com.vivektenthouse.vivektenthousebackend.servicecatalog.dto.ServiceResponse;
import com.vivektenthouse.vivektenthousebackend.servicecatalog.entity.Service;
import com.vivektenthouse.vivektenthousebackend.servicecatalog.repository.ServiceRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class EnquiryService {

    private static final Map<EnquiryStatus, Set<EnquiryStatus>> ALLOWED_TRANSITIONS = Map.of(
            EnquiryStatus.PENDING, EnumSet.of(EnquiryStatus.CONTACTED, EnquiryStatus.REJECTED),
            EnquiryStatus.CONTACTED, EnumSet.of(EnquiryStatus.QUOTATION_SENT, EnquiryStatus.CONFIRMED,
                    EnquiryStatus.REJECTED),
            EnquiryStatus.QUOTATION_SENT, EnumSet.of(EnquiryStatus.CONFIRMED, EnquiryStatus.REJECTED),
            EnquiryStatus.CONFIRMED, EnumSet.noneOf(EnquiryStatus.class),
            EnquiryStatus.REJECTED, EnumSet.noneOf(EnquiryStatus.class)
    );

    private final EnquiryRepository enquiryRepository;
    private final CustomerRepository customerRepository;
    private final ServiceRepository serviceRepository;

    public EnquiryService(EnquiryRepository enquiryRepository,
                          CustomerRepository customerRepository,
                          ServiceRepository serviceRepository) {
        this.enquiryRepository = enquiryRepository;
        this.customerRepository = customerRepository;
        this.serviceRepository = serviceRepository;
    }

    @Transactional
    public EnquiryResponse createEnquiry(EnquiryRequest request) {
        Customer customer = resolveCustomer(request.getCustomerId());
        Set<Service> services = resolveServices(request.getServiceIds());

        Enquiry enquiry = new Enquiry();
        enquiry.setCustomer(customer);
        enquiry.setCustomerName(request.getCustomerName());
        enquiry.setCustomerPhone(request.getCustomerPhone());
        enquiry.setCustomerEmail(request.getCustomerEmail());
        enquiry.setEventType(request.getEventType());
        enquiry.setEventDate(request.getEventDate());
        enquiry.setEventLocation(request.getEventLocation());
        enquiry.setMessage(request.getMessage());
        enquiry.setStatus(EnquiryStatus.PENDING);
        enquiry.setServices(services);

        Enquiry savedEnquiry = enquiryRepository.save(enquiry);
        return toResponse(savedEnquiry);
    }

    public List<EnquiryResponse> getAllEnquiries() {
        return enquiryRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public EnquiryResponse getEnquiryById(Long id) {
        Enquiry enquiry = findEnquiry(id);
        return toResponse(enquiry);
    }

    @Transactional
    public EnquiryResponse updateEnquiry(Long id, EnquiryRequest request) {
        Enquiry existingEnquiry = findEnquiry(id);
        Customer customer = resolveCustomer(request.getCustomerId());
        Set<Service> services = resolveServices(request.getServiceIds());

        existingEnquiry.setCustomer(customer);
        existingEnquiry.setCustomerName(request.getCustomerName());
        existingEnquiry.setCustomerPhone(request.getCustomerPhone());
        existingEnquiry.setCustomerEmail(request.getCustomerEmail());
        existingEnquiry.setEventType(request.getEventType());
        existingEnquiry.setEventDate(request.getEventDate());
        existingEnquiry.setEventLocation(request.getEventLocation());
        existingEnquiry.setMessage(request.getMessage());
        existingEnquiry.setServices(services);

        Enquiry updatedEnquiry = enquiryRepository.save(existingEnquiry);
        return toResponse(updatedEnquiry);
    }

    @Transactional
    public EnquiryResponse updateEnquiryStatus(Long id, EnquiryStatus newStatus) {
        Enquiry existingEnquiry = findEnquiry(id);
        EnquiryStatus currentStatus = existingEnquiry.getStatus();

        if (currentStatus != newStatus) {
            Set<EnquiryStatus> allowedStatuses = ALLOWED_TRANSITIONS.get(currentStatus);
            if (allowedStatuses == null || !allowedStatuses.contains(newStatus)) {
                throw new InvalidEnquiryStatusTransitionException(
                        "Invalid status transition from " + currentStatus + " to " + newStatus
                );
            }
            existingEnquiry.setStatus(newStatus);
        }

        Enquiry updatedEnquiry = enquiryRepository.save(existingEnquiry);
        return toResponse(updatedEnquiry);
    }

    @Transactional
    public void deleteEnquiry(Long id) {
        Enquiry existingEnquiry = findEnquiry(id);
        enquiryRepository.delete(existingEnquiry);
    }

    private Enquiry findEnquiry(Long id) {
        return enquiryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Enquiry not found with id: " + id));
    }

    private Customer resolveCustomer(Long customerId) {
        if (customerId == null) {
            return null;
        }
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found with id: " + customerId));
    }

    private Set<Service> resolveServices(Set<Long> serviceIds) {
        Set<Service> services = new LinkedHashSet<>();
        for (Long serviceId : serviceIds) {
            Service service = serviceRepository.findById(serviceId)
                    .orElseThrow(() -> new EntityNotFoundException("Service not found with id: " + serviceId));
            services.add(service);
        }
        return services;
    }

    private EnquiryResponse toResponse(Enquiry enquiry) {
        List<ServiceResponse> services = enquiry.getServices()
                .stream()
                .map(this::toServiceResponse)
                .toList();

        Long customerId = enquiry.getCustomer() == null ? null : enquiry.getCustomer().getId();

        return new EnquiryResponse(
                enquiry.getId(),
                customerId,
                enquiry.getCustomerName(),
                enquiry.getCustomerPhone(),
                enquiry.getCustomerEmail(),
                enquiry.getEventType(),
                enquiry.getEventDate(),
                enquiry.getEventLocation(),
                enquiry.getMessage(),
                enquiry.getStatus(),
                services,
                enquiry.getCreatedAt(),
                enquiry.getUpdatedAt()
        );
    }

    private ServiceResponse toServiceResponse(Service service) {
        return new ServiceResponse(
                service.getId(),
                service.getName(),
                service.getDescription(),
                service.getBasePrice(),
                service.getCategory(),
                service.getActive(),
                service.getImageUrl(),
                service.getCreatedAt(),
                service.getUpdatedAt()
        );
    }
}
