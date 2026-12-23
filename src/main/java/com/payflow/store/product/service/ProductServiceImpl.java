package com.payflow.store.product.service;

import com.payflow.store.category.entity.Category;
import com.payflow.store.category.entity.CategoryStatus;
import com.payflow.store.category.repository.CategoryRepository;
import com.payflow.store.product.dto.ProductRequest;
import com.payflow.store.product.dto.ProductResponse;
import com.payflow.store.product.entity.Product;
import com.payflow.store.product.entity.ProductStatus;
import com.payflow.store.product.repository.ProductRepository;
import com.payflow.store.shared.exception.BusinessRuleException;
import com.payflow.store.shared.exception.DuplicateResourceException;
import com.payflow.store.shared.exception.ResourceNotFoundException;
import org.hibernate.validator.cfg.defs.UUIDDef;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService{

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<ProductResponse> findAll() {
        return productRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<ProductResponse> findAllActivate() {
        return productRepository.findAllByStatus(ProductStatus.ACTIVE)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<ProductResponse> findAllActiveByCategory(UUID categoryId) {
        findCategoryOrThrow(categoryId);
        return productRepository.findAllByCategory_IdAndStatus(categoryId, ProductStatus.ACTIVE)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ProductResponse findById(UUID id) {
        Product product = findProductOrThrow(id);
        return toResponse(product);
    }

    @Transactional
    @Override
    public ProductResponse create(ProductRequest request) {
        String sku = request.sku().trim();
        if (productRepository.existsBySku(sku)) {
            throw new DuplicateResourceException("Ya existe un producto con el SKu: " + sku);
        }

        Category category = findActiveCategoryOrThrow(request.categoryId());
        Product product = new Product(
                category,
                sku,
                request.name().trim(),
                request.description(),
                request.price(),
                request.currency() != null ? request.currency() : "PEN"
        );

        Product savedProduct = productRepository.save(product);
        return toResponse(savedProduct);
    }

    @Transactional
    @Override
    public ProductResponse update(UUID id, ProductRequest request) {
        Product product = findProductOrThrow(id);
        String sku = request.sku().trim();
        boolean skuChanged = !product.getSku().equals(sku);

        if (skuChanged && productRepository.existsBySku(sku)) {
            throw new DuplicateResourceException("Ya existe un producto con el SKU: " + sku);
        }

        Category category = findActiveCategoryOrThrow(request.categoryId());

        product.setCategory(category);
        product.setSku(sku);
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCurrency(request.currency() != null ? request.currency() : "PEN");

        Product updatedProduct = productRepository.saveAndFlush(product);

        return toResponse(updatedProduct);
    }

    @Override
    public void deactivate(UUID id) {

        Product product = findProductOrThrow(id);
        product.setStatus(ProductStatus.INACTIVE);

    }

    private Product findProductOrThrow(UUID id){
        return productRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("No se encontro el producto con Id: " + id));
    }

    private Category findCategoryOrThrow(UUID categoryId){
        return categoryRepository.findById(categoryId)
                .orElseThrow(()-> new ResourceNotFoundException("No se encontro la categoria con ID: " + categoryId));
    }

    private Category findActiveCategoryOrThrow(UUID categoryId){
        Category category = findCategoryOrThrow(categoryId);
        if (category.getStatus() != CategoryStatus.ACTIVE) {
            throw new BusinessRuleException("No se puede registrar productos en una categoria inactiva");
        }
        return category;
    }

    private ProductResponse toResponse(Product product){
        return new ProductResponse(
                product.getId(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCurrency(),
                product.getStatus(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
