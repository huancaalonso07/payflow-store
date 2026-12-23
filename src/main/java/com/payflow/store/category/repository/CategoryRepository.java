package com.payflow.store.category.repository;

import com.payflow.store.category.entity.Category;
import com.payflow.store.category.entity.CategoryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

    Optional<Category> findByName(String name);
    boolean existsByName(String name);
    List<Category> findAllByStatus(CategoryStatus status);
}
