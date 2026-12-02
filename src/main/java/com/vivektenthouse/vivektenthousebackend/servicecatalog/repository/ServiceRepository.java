package com.vivektenthouse.vivektenthousebackend.servicecatalog.repository;

import com.vivektenthouse.vivektenthousebackend.servicecatalog.entity.Service;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceRepository extends JpaRepository<Service, Long> {

    boolean existsByNameIgnoreCaseAndCategoryIgnoreCase(String name, String category);

    boolean existsByNameIgnoreCaseAndCategoryIgnoreCaseAndIdNot(String name, String category, Long id);
}
