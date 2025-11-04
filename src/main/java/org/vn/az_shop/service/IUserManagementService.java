package org.vn.az_shop.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vn.az_shop.dto.request.ChangePasswordRequest;
import org.vn.az_shop.dto.request.CreateUserRequest;
import org.vn.az_shop.dto.request.UpdateUserRequest;
import org.vn.az_shop.dto.request.UserFilterRequest;
import org.vn.az_shop.dto.response.RoleResponse;
import org.vn.az_shop.dto.response.UserResponse;

import java.util.List;

public interface IUserManagementService {
    
    // User Management
    UserResponse createUser(CreateUserRequest request);
    UserResponse updateUser(Long userId, UpdateUserRequest request);
    void deleteUser(Long userId);
    UserResponse getUserById(Long userId);
    Page<UserResponse> getAllUsers(Pageable pageable);
    Page<UserResponse> searchUsers(String keyword, Pageable pageable);
    Page<UserResponse> getUsersWithFilters(UserFilterRequest filterRequest);
    
    // User Status Management
    void activateUser(Long userId);
    void deactivateUser(Long userId);
    
    // Password Management
    void changeUserPassword(Long userId, ChangePasswordRequest request);
    void resetUserPassword(Long userId, String newPassword);
    
    // Role Management
    List<RoleResponse> getAllRoles();
    void assignRolesToUser(Long userId, List<String> roleNames);
    void removeRolesFromUser(Long userId, List<String> roleNames);
    
    // Statistics
    long getTotalUsers();
    long getActiveUsers();
    long getInactiveUsers();
}
