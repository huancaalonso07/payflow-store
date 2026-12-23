package com.payflow.store.user.service;

import com.payflow.store.user.dto.UserCreateRequest;
import com.payflow.store.user.dto.UserResponse;
import com.payflow.store.user.dto.UserUpdateRequest;

import java.util.List;
import java.util.UUID;

public interface UserService {

    List<UserResponse> findAll();
    List<UserResponse> findAllActive();
    UserResponse findById(UUID id);
    UserResponse create(UserCreateRequest request);
    UserResponse update(UUID id, UserUpdateRequest request);
    void deactivate(UUID id);
}
