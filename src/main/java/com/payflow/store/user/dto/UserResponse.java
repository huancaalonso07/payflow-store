package com.payflow.store.user.dto;

import com.payflow.store.user.entity.UserStatus;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String fullName,
        String phone,
        UserStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
