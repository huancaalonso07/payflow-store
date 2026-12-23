package com.payflow.store.category.dto;

import com.payflow.store.category.entity.CategoryStatus;

import java.time.Instant;
import java.util.UUID;

public record CategoryResponse(
        UUID id,
        String name,
        String description,
        CategoryStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
