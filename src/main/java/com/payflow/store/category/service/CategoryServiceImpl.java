package com.payflow.store.category.service;

import com.payflow.store.category.dto.CategoryRequest;
import com.payflow.store.category.dto.CategoryResponse;
import com.payflow.store.category.entity.Category;
import com.payflow.store.category.entity.CategoryStatus;
import com.payflow.store.category.repository.CategoryRepository;
import com.payflow.store.shared.exception.DuplicateResourceException;
import com.payflow.store.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService{

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll()
                .stream().map(this::toResponse)
                .toList();
    }

    @Override
    public CategoryResponse findById(UUID id) {
        Category category = findCategoryOrThrow(id);
        return toResponse(category);
    }

    @Override
    public List<CategoryResponse> findAllActive() {
        return categoryRepository.findAllByStatus(CategoryStatus.ACTIVE)
                .stream().map(this::toResponse)
                .toList();
    }

    @Transactional
    @Override
    public CategoryResponse create(CategoryRequest request) {
        if(categoryRepository.existsByName(request.name())){
            throw new DuplicateResourceException(
                    "Ya existe una categoria con el nombre: " + request.name()
            );
        }
        Category category = new Category(
                request.name().trim(),
                request.description()
        );

        Category savedCategory = categoryRepository.save(category);
        return toResponse(savedCategory);
    }

    @Transactional
    @Override
    public CategoryResponse update(UUID id, CategoryRequest request) {
        Category category = findCategoryOrThrow(id);
        boolean nameChanged = !category.getName().equals(request.name().trim());

        if (nameChanged && categoryRepository.existsByName(request.name().trim())){
            throw  new DuplicateResourceException(
                    "Ya existe una categoria con el nombre: " + request.name()
            );
        }
        category.setName(request.name().trim());
        category.setDescription(request.description());
        Category updateCategory = categoryRepository.saveAndFlush(category);

        return toResponse(updateCategory);
    }

    @Transactional
    @Override
    public void deactivate(UUID id) {
        Category category = findCategoryOrThrow(id);
        category.setStatus(CategoryStatus.INACTIVE);

    }

    private Category findCategoryOrThrow(UUID id){
        return categoryRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("No se encontro la categoria con ID: " + id));
    }

    private CategoryResponse toResponse(Category category){
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getStatus(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
