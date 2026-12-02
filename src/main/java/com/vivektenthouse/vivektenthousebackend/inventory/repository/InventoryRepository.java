package com.vivektenthouse.vivektenthousebackend.inventory.repository;

import com.vivektenthouse.vivektenthousebackend.inventory.entity.InventoryItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<InventoryItem, Long> {

    List<InventoryItem> findAllByOrderByNameAscIdAsc();

    List<InventoryItem> findByCategoryIgnoreCaseOrderByNameAscIdAsc(String category);

    List<InventoryItem> findByNameContainingIgnoreCaseOrderByNameAscIdAsc(String name);

    @Query("""
            select i
            from InventoryItem i
            where lower(i.name) like lower(concat('%', :keyword, '%'))
               or lower(i.category) like lower(concat('%', :keyword, '%'))
            order by i.name asc, i.id asc
            """)
    List<InventoryItem> searchByNameOrCategory(@Param("keyword") String keyword);

    @Query("""
            select i
            from InventoryItem i
            where i.availableQuantity <= i.lowStockThreshold
            order by i.availableQuantity asc, i.name asc
            """)
    List<InventoryItem> findLowStockItems();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from InventoryItem i where i.id = :id")
    Optional<InventoryItem> findByIdForUpdate(@Param("id") Long id);
}
