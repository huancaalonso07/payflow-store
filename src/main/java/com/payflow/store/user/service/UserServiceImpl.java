package com.payflow.store.user.service;

import com.payflow.store.shared.exception.DuplicateResourceException;
import com.payflow.store.shared.exception.ResourceNotFoundException;
import com.payflow.store.user.dto.UserCreateRequest;
import com.payflow.store.user.dto.UserResponse;
import com.payflow.store.user.dto.UserUpdateRequest;
import com.payflow.store.user.entity.User;
import com.payflow.store.user.entity.UserStatus;
import com.payflow.store.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<UserResponse> findAll() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<UserResponse> findAllActive() {
        return userRepository.findAllByStatus(UserStatus.ACTIVE)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public UserResponse findById(UUID id) {
        User user = findUserOrThrow(id);
        return toResponse(user);
    }

    @Transactional
    @Override
    public UserResponse create(UserCreateRequest request) {

        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Ya existe un usuario con el correo: " + email);
        }
        String passwordHash = passwordEncoder.encode(request.password());
        User user = new User(
                email,
                passwordHash,
                request.fullName(),
                normalizePhone(request.phone())
        );
        User savedUser = userRepository.save(user);
        return toResponse(savedUser);
    }

    @Transactional
    @Override
    public UserResponse update(UUID id, UserUpdateRequest request) {
        User user = findUserOrThrow(id);
        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateResourceException("El correo ya esta registrado por otro usuario: " + email);
        }
        user.setEmail(email);
        user.setFullName(request.fullName().trim());
        user.setPhone(normalizePhone(request.phone()));

        User updatedUser = userRepository.save(user);

        return toResponse(updatedUser);
    }

    @Override
    public void deactivate(UUID id) {
        User user = findUserOrThrow(id);
        user.setStatus(UserStatus.INACTIVE);
    }

    private User findUserOrThrow(UUID id){
        return userRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("No se encontro usuario con ID: " + id));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        return phone.trim();
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
