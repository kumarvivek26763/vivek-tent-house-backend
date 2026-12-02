package com.vivektenthouse.vivektenthousebackend.inventory.repository;

import com.vivektenthouse.vivektenthousebackend.inventory.entity.InventoryAllocation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InventoryAllocationRepository extends JpaRepository<InventoryAllocation, Long> {

    @Override
    @EntityGraph(attributePaths = {"booking", "inventoryItem"})
    List<InventoryAllocation> findAll();

    @Override
    @EntityGraph(attributePaths = {"booking", "inventoryItem"})
    Optional<InventoryAllocation> findById(Long id);

    @EntityGraph(attributePaths = {"booking", "inventoryItem"})
    List<InventoryAllocation> findByBookingIdOrderByAllocatedAtDescIdDesc(Long bookingId);

    @EntityGraph(attributePaths = {"booking", "inventoryItem"})
    List<InventoryAllocation> findByInventoryItemIdOrderByAllocatedAtDescIdDesc(Long inventoryItemId);

    boolean existsByInventoryItemId(Long inventoryItemId);

    @Query("""
            select count(a)
            from InventoryAllocation a
            where a.inventoryItem.id = :inventoryItemId
              and (a.allocatedQuantity - a.returnedQuantity - a.damagedQuantity - a.lostQuantity) > 0
            """)
    long countActiveAllocationsByInventoryItemId(@Param("inventoryItemId") Long inventoryItemId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from InventoryAllocation a where a.id = :id")
    Optional<InventoryAllocation> findByIdForUpdate(@Param("id") Long id);
}
