package com.hotel.management.service;

import com.hotel.management.dto.request.UpdateUserRequest;
import com.hotel.management.dto.response.UserResponse;
import com.hotel.management.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    Page<UserResponse> getAllUsers(Role role, Pageable pageable);
    UserResponse getUserById(Long id);
    UserResponse getCurrentUser(String email);
    UserResponse updateUser(Long id, UpdateUserRequest request);
    UserResponse updateRole(Long id, Role role);
    void deactivateUser(Long id);
}
