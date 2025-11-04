package org.vn.az_shop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.vn.az_shop.dto.request.ChangePasswordRequest;
import org.vn.az_shop.dto.request.CreateUserRequest;
import org.vn.az_shop.dto.request.UpdateUserRequest;
import org.vn.az_shop.dto.request.UserFilterRequest;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.dto.response.RoleResponse;
import org.vn.az_shop.dto.response.UserResponse;
import org.vn.az_shop.service.IUserManagementService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
@Tag(name = "User Management", description = "API quản lý người dùng - Chỉ dành cho ADMIN")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('ADMIN')")
@CrossOrigin(origins = {"http://localhost:5173", "https://localhost:5173", "http://46.250.228.124"}, allowCredentials = "true")
@Slf4j
public class UserManagementController {

    @Autowired
    private IUserManagementService userManagementService;

    @PostMapping
    @Operation(summary = "Tạo người dùng mới", description = "Tạo tài khoản người dùng mới - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody CreateUserRequest request) {
        try {
            UserResponse user = userManagementService.createUser(request);
            return ResponseEntity.ok(ApiResponse.success(user, "Tạo người dùng thành công"));
        } catch (Exception e) {
            log.error("Error creating user", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{userId}")
    @Operation(summary = "Cập nhật người dùng", description = "Cập nhật thông tin người dùng - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRequest request) {
        try {
            UserResponse user = userManagementService.updateUser(userId, request);
            return ResponseEntity.ok(ApiResponse.success(user, "Cập nhật người dùng thành công"));
        } catch (Exception e) {
            log.error("Error updating user with ID: {}", userId, e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "Xóa người dùng", description = "Xóa tài khoản người dùng - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<Object>> deleteUser(@PathVariable Long userId) {
        try {
            userManagementService.deleteUser(userId);
            return ResponseEntity.ok(ApiResponse.success("Xóa người dùng thành công"));
        } catch (Exception e) {
            log.error("Error deleting user with ID: {}", userId, e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Lấy thông tin người dùng", description = "Lấy thông tin chi tiết người dùng - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long userId) {
        try {
            UserResponse user = userManagementService.getUserById(userId);
            return ResponseEntity.ok(ApiResponse.success(user, "Lấy thông tin người dùng thành công"));
        } catch (Exception e) {
            log.error("Error getting user with ID: {}", userId, e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    @Operation(summary = "Danh sách người dùng với bộ lọc", description = "Lấy danh sách người dùng với các bộ lọc và tìm kiếm - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getUsersWithFilters(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) List<String> roles,

            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            UserFilterRequest filterRequest = new UserFilterRequest();
            filterRequest.setKeyword(keyword);
            filterRequest.setIsActive(isActive);
            filterRequest.setRoles(roles);
            filterRequest.setSortBy(sortBy);
            filterRequest.setSortDirection(sortDirection);
            filterRequest.setPage(page);
            filterRequest.setSize(size);

            // Parse date strings if provided
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


            Page<UserResponse> users = userManagementService.getUsersWithFilters(filterRequest);
            return ResponseEntity.ok(ApiResponse.success(users, "Lấy danh sách người dùng thành công"));
        } catch (Exception e) {
            log.error("Error getting users with filters", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/search")
    @Operation(summary = "Tìm kiếm người dùng", description = "Tìm kiếm người dùng theo keyword - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> searchUsers(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        try {
            Sort sort = sortDirection.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<UserResponse> users = userManagementService.searchUsers(keyword, pageable);
            return ResponseEntity.ok(ApiResponse.success(users, "Tìm kiếm người dùng thành công"));
        } catch (Exception e) {
            log.error("Error searching users", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{userId}/activate")
    @Operation(summary = "Kích hoạt người dùng", description = "Kích hoạt tài khoản người dùng - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<Object>> activateUser(@PathVariable Long userId) {
        try {
            userManagementService.activateUser(userId);
            return ResponseEntity.ok(ApiResponse.success("Kích hoạt người dùng thành công"));
        } catch (Exception e) {
            log.error("Error activating user with ID: {}", userId, e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{userId}/deactivate")
    @Operation(summary = "Vô hiệu hóa người dùng", description = "Vô hiệu hóa tài khoản người dùng - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<Object>> deactivateUser(@PathVariable Long userId) {
        try {
            userManagementService.deactivateUser(userId);
            return ResponseEntity.ok(ApiResponse.success("Vô hiệu hóa người dùng thành công"));
        } catch (Exception e) {
            log.error("Error deactivating user with ID: {}", userId, e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{userId}/change-password")
    @Operation(summary = "Đổi mật khẩu người dùng", description = "Đổi mật khẩu cho người dùng - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<Object>> changeUserPassword(
            @PathVariable Long userId,
            @Valid @RequestBody ChangePasswordRequest request) {
        try {
            userManagementService.changeUserPassword(userId, request);
            return ResponseEntity.ok(ApiResponse.success("Đổi mật khẩu thành công"));
        } catch (Exception e) {
            log.error("Error changing password for user with ID: {}", userId, e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{userId}/reset-password")
    @Operation(summary = "Reset mật khẩu người dùng", description = "Reset mật khẩu về mặc định - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<Object>> resetUserPassword(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "123456") String newPassword) {
        try {
            userManagementService.resetUserPassword(userId, newPassword);
            return ResponseEntity.ok(ApiResponse.success("Reset mật khẩu thành công"));
        } catch (Exception e) {
            log.error("Error resetting password for user with ID: {}", userId, e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/roles")
    @Operation(summary = "Danh sách roles", description = "Lấy danh sách tất cả roles - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getAllRoles() {
        try {
            List<RoleResponse> roles = userManagementService.getAllRoles();
            return ResponseEntity.ok(ApiResponse.success(roles, "Lấy danh sách roles thành công"));
        } catch (Exception e) {
            log.error("Error getting all roles", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{userId}/roles")
    @Operation(summary = "Gán roles cho người dùng", description = "Gán danh sách roles cho người dùng - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<Object>> assignRolesToUser(
            @PathVariable Long userId,
            @RequestBody List<String> roleNames) {
        try {
            userManagementService.assignRolesToUser(userId, roleNames);
            return ResponseEntity.ok(ApiResponse.success("Gán roles thành công"));
        } catch (Exception e) {
            log.error("Error assigning roles to user with ID: {}", userId, e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{userId}/roles")
    @Operation(summary = "Xóa roles khỏi người dùng", description = "Xóa danh sách roles khỏi người dùng - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<Object>> removeRolesFromUser(
            @PathVariable Long userId,
            @RequestBody List<String> roleNames) {
        try {
            userManagementService.removeRolesFromUser(userId, roleNames);
            return ResponseEntity.ok(ApiResponse.success("Xóa roles thành công"));
        } catch (Exception e) {
            log.error("Error removing roles from user with ID: {}", userId, e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/statistics")
    @Operation(summary = "Thống kê người dùng", description = "Lấy thống kê tổng quan về người dùng - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUserStatistics() {
        try {
            Map<String, Long> statistics = new HashMap<>();
            statistics.put("totalUsers", userManagementService.getTotalUsers());
            statistics.put("activeUsers", userManagementService.getActiveUsers());
            statistics.put("inactiveUsers", userManagementService.getInactiveUsers());
            
            return ResponseEntity.ok(ApiResponse.success(statistics, "Lấy thống kê thành công"));
        } catch (Exception e) {
            log.error("Error getting user statistics", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
