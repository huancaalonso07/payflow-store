package com.payflow.store.category.controller;

import com.payflow.store.category.dto.CategoryRequest;
import com.payflow.store.category.dto.CategoryResponse;
import com.payflow.store.category.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<CategoryResponse> findAll(){
        return categoryService.findAll();
    }

    @GetMapping("/active")
    public List<CategoryResponse> findAllActive(){
        return categoryService.findAllActive();
    }

    @GetMapping("/{id}")
    public CategoryResponse findById(@PathVariable UUID id){
        return categoryService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@Valid @RequestBody CategoryRequest request){
        return categoryService.create(request);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CategoryResponse update(@PathVariable UUID id, @Valid @RequestBody CategoryRequest request){
        return categoryService.update(id, request);

    }

    @PatchMapping("/{id}/desactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id){
        categoryService.deactivate(id);
    }
}
