package com.vivektenthouse.vivektenthousebackend.inventory.service;

import com.vivektenthouse.vivektenthousebackend.booking.entity.Booking;
import com.vivektenthouse.vivektenthousebackend.booking.entity.BookingStatus;
import com.vivektenthouse.vivektenthousebackend.booking.repository.BookingRepository;
import com.vivektenthouse.vivektenthousebackend.inventory.dto.InventoryAllocationRequest;
import com.vivektenthouse.vivektenthousebackend.inventory.dto.InventoryAllocationResponse;
import com.vivektenthouse.vivektenthousebackend.inventory.dto.InventoryRequest;
import com.vivektenthouse.vivektenthousebackend.inventory.dto.InventoryResponse;
import com.vivektenthouse.vivektenthousebackend.inventory.dto.InventoryReturnRequest;
import com.vivektenthouse.vivektenthousebackend.inventory.entity.InventoryAllocation;
import com.vivektenthouse.vivektenthousebackend.inventory.entity.InventoryItem;
import com.vivektenthouse.vivektenthousebackend.inventory.enums.AllocationStatus;
import com.vivektenthouse.vivektenthousebackend.inventory.enums.InventoryCondition;
import com.vivektenthouse.vivektenthousebackend.inventory.exception.InventoryConflictException;
import com.vivektenthouse.vivektenthousebackend.inventory.exception.InvalidInventoryRequestException;
import com.vivektenthouse.vivektenthousebackend.inventory.repository.InventoryAllocationRepository;
import com.vivektenthouse.vivektenthousebackend.inventory.repository.InventoryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryAllocationRepository inventoryAllocationRepository;
    private final BookingRepository bookingRepository;

    public InventoryService(InventoryRepository inventoryRepository,
                            InventoryAllocationRepository inventoryAllocationRepository,
                            BookingRepository bookingRepository) {
        this.inventoryRepository = inventoryRepository;
        this.inventoryAllocationRepository = inventoryAllocationRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public InventoryResponse createInventoryItem(InventoryRequest request) {
        int totalQuantity = requireNonNegative(request.getTotalQuantity(), "totalQuantity");

        InventoryItem item = new InventoryItem();
        item.setName(trimToNull(request.getName()));
        item.setCategory(trimToNull(request.getCategory()));
        item.setDescription(trimToNull(request.getDescription()));
        item.setUnit(trimToNull(request.getUnit()));
        item.setLowStockThreshold(requireNonNegative(request.getLowStockThreshold(), "lowStockThreshold"));
        item.setConditionStatus(request.getConditionStatus() == null
                ? InventoryCondition.GOOD
                : request.getConditionStatus());
        item.setTotalQuantity(totalQuantity);
        item.setAvailableQuantity(totalQuantity);
        item.setAllocatedQuantity(0);
        item.setDamagedQuantity(0);
        item.setLostQuantity(0);

        InventoryItem savedItem = inventoryRepository.save(item);
        return toResponse(savedItem);
    }

    public List<InventoryResponse> getAllInventoryItems() {
        return inventoryRepository.findAllByOrderByNameAscIdAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public InventoryResponse getInventoryById(Long id) {
        return toResponse(findItem(id));
    }

    @Transactional
    public InventoryResponse updateInventoryItem(Long id, InventoryRequest request) {
        InventoryItem item = findItemForUpdate(id);
        int totalQuantity = requireNonNegative(request.getTotalQuantity(), "totalQuantity");
        int committedQuantity = item.getCommittedQuantity();

        if (totalQuantity < committedQuantity) {
            throw new InvalidInventoryRequestException(
                    "totalQuantity cannot be less than allocated + damaged + lost quantity ("
                            + committedQuantity + ") for inventory item id: " + id
            );
        }

        item.setName(trimToNull(request.getName()));
        item.setCategory(trimToNull(request.getCategory()));
        item.setDescription(trimToNull(request.getDescription()));
        item.setUnit(trimToNull(request.getUnit()));
        item.setLowStockThreshold(requireNonNegative(request.getLowStockThreshold(), "lowStockThreshold"));
        if (request.getConditionStatus() != null) {
            item.setConditionStatus(request.getConditionStatus());
        }
        item.setTotalQuantity(totalQuantity);
        item.setAvailableQuantity(totalQuantity - committedQuantity);

        InventoryItem savedItem = inventoryRepository.save(item);
        return toResponse(savedItem);
    }

    @Transactional
    public void deleteInventoryItem(Long id) {
        InventoryItem item = findItemForUpdate(id);

        if (inventoryAllocationRepository.countActiveAllocationsByInventoryItemId(id) > 0) {
            throw new InventoryConflictException(
                    "Cannot delete inventory item id: " + id + " because it has active allocations"
            );
        }
        if (inventoryAllocationRepository.existsByInventoryItemId(id)) {
            throw new InventoryConflictException(
                    "Cannot delete inventory item id: " + id + " because allocation history must be preserved"
            );
        }

        inventoryRepository.delete(item);
    }

    public List<InventoryResponse> getInventoryByCategory(String category) {
        String normalizedCategory = trimToNull(category);
        if (normalizedCategory == null) {
            throw new InvalidInventoryRequestException("category must not be blank");
        }
        return inventoryRepository.findByCategoryIgnoreCaseOrderByNameAscIdAsc(normalizedCategory)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<InventoryResponse> searchInventory(String keyword) {
        String normalizedKeyword = trimToNull(keyword);
        if (normalizedKeyword == null) {
            return getAllInventoryItems();
        }
        return inventoryRepository.searchByNameOrCategory(normalizedKeyword)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<InventoryResponse> getLowStockItems() {
        return inventoryRepository.findLowStockItems()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public InventoryAllocationResponse allocateInventoryToBooking(InventoryAllocationRequest request) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Booking not found with id: " + request.getBookingId()));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new InventoryConflictException(
                    "Cannot allocate inventory to cancelled booking id: " + booking.getId());
        }

        int requestedQuantity = requirePositive(request.getAllocatedQuantity(), "allocatedQuantity");
        InventoryItem item = findItemForUpdate(request.getInventoryItemId());

        if (requestedQuantity > item.getAvailableQuantity()) {
            throw new InventoryConflictException(
                    "Insufficient available stock for inventory item id: " + item.getId()
                            + "; requested: " + requestedQuantity
                            + ", available: " + item.getAvailableQuantity()
            );
        }

        item.setAvailableQuantity(item.getAvailableQuantity() - requestedQuantity);
        item.setAllocatedQuantity(item.getAllocatedQuantity() + requestedQuantity);
        inventoryRepository.save(item);

        InventoryAllocation allocation = new InventoryAllocation();
        allocation.setBooking(booking);
        allocation.setInventoryItem(item);
        allocation.setAllocatedQuantity(requestedQuantity);
        allocation.setReturnedQuantity(0);
        allocation.setDamagedQuantity(0);
        allocation.setLostQuantity(0);
        allocation.setAllocationStatus(AllocationStatus.ALLOCATED);
        allocation.setAllocatedAt(LocalDateTime.now());
        allocation.setNotes(trimToNull(request.getNotes()));

        InventoryAllocation savedAllocation = inventoryAllocationRepository.save(allocation);
        return toResponse(savedAllocation);
    }

    public List<InventoryAllocationResponse> getAllocationsByBooking(Long bookingId) {
        if (!bookingRepository.existsById(bookingId)) {
            throw new EntityNotFoundException("Booking not found with id: " + bookingId);
        }
        return inventoryAllocationRepository.findByBookingIdOrderByAllocatedAtDescIdDesc(bookingId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<InventoryAllocationResponse> getAllocationsByInventoryItem(Long inventoryItemId) {
        if (!inventoryRepository.existsById(inventoryItemId)) {
            throw new EntityNotFoundException("Inventory item not found with id: " + inventoryItemId);
        }
        return inventoryAllocationRepository.findByInventoryItemIdOrderByAllocatedAtDescIdDesc(inventoryItemId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public InventoryAllocationResponse getAllocationById(Long id) {
        return toResponse(findAllocation(id));
    }

    @Transactional
    public InventoryAllocationResponse returnInventory(Long allocationId, InventoryReturnRequest request) {
        InventoryAllocation allocation = findAllocationForUpdate(allocationId);
        ensureAllocationIsActive(allocation);

        int quantity = requirePositive(request.getQuantity(), "quantity");
        int outstandingQuantity = allocation.getOutstandingQuantity();

        if (quantity > outstandingQuantity) {
            throw new InvalidInventoryRequestException(
                    "Cannot return " + quantity + " units for allocation id: " + allocationId
                            + "; only " + outstandingQuantity + " units are outstanding"
            );
        }

        InventoryItem item = findItemForUpdate(allocation.getInventoryItem().getId());

        allocation.setReturnedQuantity(allocation.getReturnedQuantity() + quantity);
        item.setAllocatedQuantity(item.getAllocatedQuantity() - quantity);
        item.setAvailableQuantity(item.getAvailableQuantity() + quantity);

        appendNotes(allocation, request.getNotes());
        refreshAllocationStatus(allocation);

        inventoryRepository.save(item);
        InventoryAllocation savedAllocation = inventoryAllocationRepository.save(allocation);
        return toResponse(savedAllocation);
    }

    @Transactional
    public InventoryAllocationResponse recordDamagedInventory(Long allocationId, InventoryReturnRequest request) {
        InventoryAllocation allocation = findAllocationForUpdate(allocationId);
        ensureAllocationIsActive(allocation);

        int quantity = requirePositive(request.getQuantity(), "quantity");
        int outstandingQuantity = allocation.getOutstandingQuantity();

        if (quantity > outstandingQuantity) {
            throw new InvalidInventoryRequestException(
                    "Cannot record " + quantity + " damaged units for allocation id: " + allocationId
                            + "; only " + outstandingQuantity + " units are outstanding"
            );
        }

        InventoryItem item = findItemForUpdate(allocation.getInventoryItem().getId());

        allocation.setDamagedQuantity(allocation.getDamagedQuantity() + quantity);
        item.setAllocatedQuantity(item.getAllocatedQuantity() - quantity);
        item.setDamagedQuantity(item.getDamagedQuantity() + quantity);
        if (item.getConditionStatus() == InventoryCondition.GOOD) {
            item.setConditionStatus(InventoryCondition.DAMAGED);
        }

        appendNotes(allocation, request.getNotes());
        refreshAllocationStatus(allocation);

        inventoryRepository.save(item);
        InventoryAllocation savedAllocation = inventoryAllocationRepository.save(allocation);
        return toResponse(savedAllocation);
    }

    @Transactional
    public InventoryAllocationResponse recordLostInventory(Long allocationId, InventoryReturnRequest request) {
        InventoryAllocation allocation = findAllocationForUpdate(allocationId);
        ensureAllocationIsActive(allocation);

        int quantity = requirePositive(request.getQuantity(), "quantity");
        int outstandingQuantity = allocation.getOutstandingQuantity();

        if (quantity > outstandingQuantity) {
            throw new InvalidInventoryRequestException(
                    "Cannot record " + quantity + " lost units for allocation id: " + allocationId
                            + "; only " + outstandingQuantity + " units are outstanding"
            );
        }

        InventoryItem item = findItemForUpdate(allocation.getInventoryItem().getId());

        allocation.setLostQuantity(allocation.getLostQuantity() + quantity);
        item.setAllocatedQuantity(item.getAllocatedQuantity() - quantity);
        item.setLostQuantity(item.getLostQuantity() + quantity);

        appendNotes(allocation, request.getNotes());
        refreshAllocationStatus(allocation);

        inventoryRepository.save(item);
        InventoryAllocation savedAllocation = inventoryAllocationRepository.save(allocation);
        return toResponse(savedAllocation);
    }

    private InventoryItem findItem(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inventory item not found with id: " + id));
    }

    private InventoryItem findItemForUpdate(Long id) {
        return inventoryRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new EntityNotFoundException("Inventory item not found with id: " + id));
    }

    private InventoryAllocation findAllocation(Long id) {
        return inventoryAllocationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inventory allocation not found with id: " + id));
    }

    private InventoryAllocation findAllocationForUpdate(Long id) {
        return inventoryAllocationRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new EntityNotFoundException("Inventory allocation not found with id: " + id));
    }

    private void ensureAllocationIsActive(InventoryAllocation allocation) {
        AllocationStatus status = allocation.getAllocationStatus();
        if (status == AllocationStatus.RETURNED || status == AllocationStatus.CLOSED
                || allocation.getOutstandingQuantity() <= 0) {
            throw new InventoryConflictException(
                    "Inventory allocation id: " + allocation.getId()
                            + " is already completed with status: " + status);
        }
    }

    private void refreshAllocationStatus(InventoryAllocation allocation) {
        if (allocation.getOutstandingQuantity() <= 0) {
            allocation.setAllocationStatus(AllocationStatus.RETURNED);
            allocation.setReturnedAt(LocalDateTime.now());
            return;
        }

        int processedQuantity = allocation.getReturnedQuantity()
                + allocation.getDamagedQuantity()
                + allocation.getLostQuantity();
        if (processedQuantity > 0) {
            allocation.setAllocationStatus(AllocationStatus.PARTIALLY_RETURNED);
        }
    }

    private int requireNonNegative(Integer quantity, String fieldName) {
        if (quantity == null || quantity < 0) {
            throw new InvalidInventoryRequestException(fieldName + " must not be negative");
        }
        return quantity;
    }

    private int requirePositive(Integer quantity, String fieldName) {
        if (quantity == null || quantity <= 0) {
            throw new InvalidInventoryRequestException(fieldName + " must be greater than zero");
        }
        return quantity;
    }

    private void appendNotes(InventoryAllocation allocation, String notes) {
        String addition = trimToNull(notes);
        if (addition == null) {
            return;
        }
        String existing = trimToNull(allocation.getNotes());
        allocation.setNotes(existing == null ? addition : existing + " | " + addition);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private InventoryResponse toResponse(InventoryItem item) {
        return new InventoryResponse(
                item.getId(),
                item.getName(),
                item.getCategory(),
                item.getDescription(),
                item.getTotalQuantity(),
                item.getAvailableQuantity(),
                item.getAllocatedQuantity(),
                item.getDamagedQuantity(),
                item.getLostQuantity(),
                item.getUnit(),
                item.getLowStockThreshold(),
                item.getConditionStatus(),
                item.isLowStock(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }

    private InventoryAllocationResponse toResponse(InventoryAllocation allocation) {
        Booking booking = allocation.getBooking();
        InventoryItem item = allocation.getInventoryItem();

        return new InventoryAllocationResponse(
                allocation.getId(),
                booking == null ? null : booking.getId(),
                booking == null ? null : booking.getBookingNumber(),
                item == null ? null : item.getId(),
                item == null ? null : item.getName(),
                allocation.getAllocatedQuantity(),
                allocation.getReturnedQuantity(),
                allocation.getDamagedQuantity(),
                allocation.getLostQuantity(),
                allocation.getOutstandingQuantity(),
                allocation.getAllocationStatus(),
                allocation.getAllocatedAt(),
                allocation.getReturnedAt(),
                allocation.getNotes()
        );
    }
}
