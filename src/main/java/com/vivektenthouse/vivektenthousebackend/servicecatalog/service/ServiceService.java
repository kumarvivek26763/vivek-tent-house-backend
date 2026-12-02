package com.vivektenthouse.vivektenthousebackend.servicecatalog.service;

import com.vivektenthouse.vivektenthousebackend.servicecatalog.dto.ServiceRequest;
import com.vivektenthouse.vivektenthousebackend.servicecatalog.dto.ServiceResponse;
import com.vivektenthouse.vivektenthousebackend.servicecatalog.entity.Service;
import com.vivektenthouse.vivektenthousebackend.servicecatalog.exception.DuplicateServiceException;
import com.vivektenthouse.vivektenthousebackend.servicecatalog.repository.ServiceRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class ServiceService {

    private final ServiceRepository serviceRepository;

    public ServiceService(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    @Transactional
    public ServiceResponse createService(ServiceRequest request) {
        if (serviceRepository.existsByNameIgnoreCaseAndCategoryIgnoreCase(request.getName(), request.getCategory())) {
            throw new DuplicateServiceException(
                    "Service already exists with name: " + request.getName()
                            + " and category: " + request.getCategory()
            );
        }

        Service service = toEntity(request);
        Service savedService = serviceRepository.save(service);
        return toResponse(savedService);
    }

    public List<ServiceResponse> getAllServices() {
        return serviceRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ServiceResponse getServiceById(Long id) {
        Service service = findService(id);
        return toResponse(service);
    }

    @Transactional
    public ServiceResponse updateService(Long id, ServiceRequest request) {
        Service existingService = findService(id);

        if (serviceRepository.existsByNameIgnoreCaseAndCategoryIgnoreCaseAndIdNot(
                request.getName(), request.getCategory(), id)) {
            throw new DuplicateServiceException(
                    "Service already exists with name: " + request.getName()
                            + " and category: " + request.getCategory()
            );
        }

        existingService.setName(request.getName());
        existingService.setDescription(request.getDescription());
        existingService.setBasePrice(request.getBasePrice());
        existingService.setCategory(request.getCategory());
        existingService.setActive(request.getActive());
        existingService.setImageUrl(request.getImageUrl());

        Service updatedService = serviceRepository.save(existingService);
        return toResponse(updatedService);
    }

    @Transactional
    public void deleteService(Long id) {
        Service existingService = findService(id);
        serviceRepository.delete(existingService);
    }

    @Transactional
    public ServiceResponse updateServiceStatus(Long id, Boolean active) {
        Service existingService = findService(id);
        existingService.setActive(active);

        Service updatedService = serviceRepository.save(existingService);
        return toResponse(updatedService);
    }

    private Service findService(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Service not found with id: " + id));
    }

    private Service toEntity(ServiceRequest request) {
        Service service = new Service();
        service.setName(request.getName());
        service.setDescription(request.getDescription());
        service.setBasePrice(request.getBasePrice());
        service.setCategory(request.getCategory());
        service.setActive(request.getActive());
        service.setImageUrl(request.getImageUrl());
        return service;
    }

    private ServiceResponse toResponse(Service service) {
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
