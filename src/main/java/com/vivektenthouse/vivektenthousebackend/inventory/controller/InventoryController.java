package com.vivektenthouse.vivektenthousebackend.inventory.controller;

import com.vivektenthouse.vivektenthousebackend.inventory.dto.InventoryAllocationRequest;
import com.vivektenthouse.vivektenthousebackend.inventory.dto.InventoryAllocationResponse;
import com.vivektenthouse.vivektenthousebackend.inventory.dto.InventoryRequest;
import com.vivektenthouse.vivektenthousebackend.inventory.dto.InventoryResponse;
import com.vivektenthouse.vivektenthousebackend.inventory.dto.InventoryReturnRequest;
import com.vivektenthouse.vivektenthousebackend.inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    public ResponseEntity<InventoryResponse> createInventoryItem(
            @Valid @RequestBody InventoryRequest request) {
        InventoryResponse createdItem = inventoryService.createInventoryItem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdItem);
    }

    @GetMapping
    public ResponseEntity<List<InventoryResponse>> getAllInventoryItems() {
        return ResponseEntity.ok(inventoryService.getAllInventoryItems());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InventoryResponse> getInventoryById(@PathVariable Long id) {
        return ResponseEntity.ok(inventoryService.getInventoryById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InventoryResponse> updateInventoryItem(@PathVariable Long id,
                                                                 @Valid @RequestBody InventoryRequest request) {
        return ResponseEntity.ok(inventoryService.updateInventoryItem(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInventoryItem(@PathVariable Long id) {
        inventoryService.deleteInventoryItem(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<InventoryResponse>> getInventoryByCategory(@PathVariable String category) {
        return ResponseEntity.ok(inventoryService.getInventoryByCategory(category));
    }

    @GetMapping("/search")
    public ResponseEntity<List<InventoryResponse>> searchInventory(
            @RequestParam(name = "keyword", required = false) String keyword) {
        return ResponseEntity.ok(inventoryService.searchInventory(keyword));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<InventoryResponse>> getLowStockItems() {
        return ResponseEntity.ok(inventoryService.getLowStockItems());
    }

    @PostMapping("/allocations")
    public ResponseEntity<InventoryAllocationResponse> allocateInventoryToBooking(
            @Valid @RequestBody InventoryAllocationRequest request) {
        InventoryAllocationResponse allocation = inventoryService.allocateInventoryToBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(allocation);
    }

    @GetMapping("/allocations/booking/{bookingId}")
    public ResponseEntity<List<InventoryAllocationResponse>> getAllocationsByBooking(
            @PathVariable Long bookingId) {
        return ResponseEntity.ok(inventoryService.getAllocationsByBooking(bookingId));
    }

    @GetMapping("/allocations/item/{inventoryItemId}")
    public ResponseEntity<List<InventoryAllocationResponse>> getAllocationsByInventoryItem(
            @PathVariable Long inventoryItemId) {
        return ResponseEntity.ok(inventoryService.getAllocationsByInventoryItem(inventoryItemId));
    }

    @GetMapping("/allocations/{id}")
    public ResponseEntity<InventoryAllocationResponse> getAllocationById(@PathVariable Long id) {
        return ResponseEntity.ok(inventoryService.getAllocationById(id));
    }

    @PatchMapping("/allocations/{id}/return")
    public ResponseEntity<InventoryAllocationResponse> returnInventory(
            @PathVariable Long id,
            @Valid @RequestBody InventoryReturnRequest request) {
        return ResponseEntity.ok(inventoryService.returnInventory(id, request));
    }

    @PatchMapping("/allocations/{id}/damage")
    public ResponseEntity<InventoryAllocationResponse> recordDamagedInventory(
            @PathVariable Long id,
            @Valid @RequestBody InventoryReturnRequest request) {
        return ResponseEntity.ok(inventoryService.recordDamagedInventory(id, request));
    }

    @PatchMapping("/allocations/{id}/loss")
    public ResponseEntity<InventoryAllocationResponse> recordLostInventory(
            @PathVariable Long id,
            @Valid @RequestBody InventoryReturnRequest request) {
        return ResponseEntity.ok(inventoryService.recordLostInventory(id, request));
    }
}
