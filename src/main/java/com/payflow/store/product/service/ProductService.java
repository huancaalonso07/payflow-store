package com.payflow.store.product.service;

import com.payflow.store.product.dto.ProductRequest;
import com.payflow.store.product.dto.ProductResponse;

import java.util.List;
import java.util.UUID;

public interface ProductService {

    List<ProductResponse> findAll();
    List<ProductResponse> findAllActivate();
    List<ProductResponse> findAllActiveByCategory(UUID categoryId);
    ProductResponse findById(UUID id);
    ProductResponse create(ProductRequest request);
    ProductResponse update(UUID id, ProductRequest request);
    void deactivate(UUID id);
}
