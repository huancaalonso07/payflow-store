package com.payflow.store.product.repository;

import com.payflow.store.product.entity.Product;
import com.payflow.store.product.entity.ProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    Optional<Product> findBySku(String sku);
    boolean existsBySku(String sku);
    List<Product> findAllByStatus(ProductStatus status);
    List<Product> findAllByCategory_IdAndStatus(UUID categoryId, ProductStatus status);
}
