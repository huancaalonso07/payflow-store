package com.payflow.store.category.service;

import com.payflow.store.category.dto.CategoryRequest;
import com.payflow.store.category.dto.CategoryResponse;
import com.payflow.store.category.entity.CategoryStatus;

import java.util.List;
import java.util.UUID;

public interface CategoryService {

    List<CategoryResponse> findAll();
    CategoryResponse findById(UUID id);
    List<CategoryResponse> findAllActive();
    CategoryResponse create(CategoryRequest request);
    CategoryResponse update(UUID id, CategoryRequest request);
    void deactivate(UUID id);
}
