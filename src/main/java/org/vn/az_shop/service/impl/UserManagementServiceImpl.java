package org.vn.az_shop.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.vn.az_shop.dto.request.ChangePasswordRequest;
import org.vn.az_shop.dto.request.CreateUserRequest;
import org.vn.az_shop.dto.request.UpdateUserRequest;
import org.vn.az_shop.dto.request.UserFilterRequest;
import org.vn.az_shop.dto.response.RoleResponse;
import org.vn.az_shop.dto.response.UserResponse;
import org.vn.az_shop.exception.AccountNotFoundException;
import org.vn.az_shop.exception.AuthenticationException;
import org.vn.az_shop.model.Account;
import org.vn.az_shop.model.Role;
import org.vn.az_shop.model.UserRole;
import org.vn.az_shop.repository.IAccountRepository;
import org.vn.az_shop.repository.IRoleRepository;
import org.vn.az_shop.service.IUserManagementService;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class UserManagementServiceImpl implements IUserManagementService {

    @Autowired
    private IAccountRepository accountRepository;

    @Autowired
    private IRoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserResponse createUser(CreateUserRequest request) {
        log.info("Creating new user with email: {}", request.getEmail());

        // Kiểm tra email đã tồn tại
        if (accountRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new AuthenticationException("Email đã được sử dụng");
        }

        // Kiểm tra username đã tồn tại
        if (accountRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new AuthenticationException("Tên người dùng đã được sử dụng");
        }

        // Tạo account mới
        Account newAccount = Account.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .isActive(request.getIsActive())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Lưu account
        Account savedAccount = accountRepository.save(newAccount);

        // Gán roles
        assignRolesToAccount(savedAccount, request.getRoles());

        log.info("User created successfully with ID: {}", savedAccount.getId());
        return convertToUserResponse(savedAccount);
    }

    @Override
    public UserResponse updateUser(Long userId, UpdateUserRequest request) {
        log.info("Updating user with ID: {}", userId);

        Account account = accountRepository.findById(userId)
                .orElseThrow(() -> new AccountNotFoundException("Không tìm thấy người dùng"));

        // Kiểm tra email đã tồn tại (trừ user hiện tại)
        accountRepository.findByEmail(request.getEmail())
                .ifPresent(existingAccount -> {
                    if (!existingAccount.getId().equals(userId)) {
                        throw new AuthenticationException("Email đã được sử dụng");
                    }
                });

        // Kiểm tra username đã tồn tại (trừ user hiện tại)
        accountRepository.findByUsername(request.getUsername())
                .ifPresent(existingAccount -> {
                    if (!existingAccount.getId().equals(userId)) {
                        throw new AuthenticationException("Tên người dùng đã được sử dụng");
                    }
                });

        // Cập nhật thông tin
        account.setUsername(request.getUsername());
        account.setEmail(request.getEmail());
        account.setIsActive(request.getIsActive());
        account.setUpdatedAt(LocalDateTime.now());

        // Cập nhật roles
        updateUserRoles(account, request.getRoles());

        Account updatedAccount = accountRepository.save(account);
        log.info("User updated successfully with ID: {}", userId);
        
        return convertToUserResponse(updatedAccount);
    }

    @Override
    public void deleteUser(Long userId) {
        log.info("Deleting user with ID: {}", userId);

        Account account = accountRepository.findById(userId)
                .orElseThrow(() -> new AccountNotFoundException("Không tìm thấy người dùng"));

        accountRepository.delete(account);
        log.info("User deleted successfully with ID: {}", userId);
    }

    @Override
    public UserResponse getUserById(Long userId) {
        Account account = accountRepository.findById(userId)
                .orElseThrow(() -> new AccountNotFoundException("Không tìm thấy người dùng"));
        
        return convertToUserResponse(account);
    }

    @Override
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return accountRepository.findAll(pageable)
                .map(this::convertToUserResponse);
    }

    @Override
    public Page<UserResponse> searchUsers(String keyword, Pageable pageable) {
        UserFilterRequest filterRequest = new UserFilterRequest();
        filterRequest.setKeyword(keyword);
        filterRequest.setPage(pageable.getPageNumber());
        filterRequest.setSize(pageable.getPageSize());

        return getUsersWithFilters(filterRequest);
    }

    @Override
    public Page<UserResponse> getUsersWithFilters(UserFilterRequest filterRequest) {
        try {
            log.info("Getting users with filters: {}", filterRequest);

            // Tạo Sort object
            Sort sort = createSort(filterRequest.getSortBy(), filterRequest.getSortDirection());

            // Tạo Pageable
            Pageable pageable = PageRequest.of(
                    filterRequest.getPage(),
                    filterRequest.getSize(),
                    sort
            );

            // Gọi repository với filters
            Page<Account> accountPage = accountRepository.findUsersWithFilters(
                    filterRequest.getKeyword(),
                    filterRequest.getIsActive(),
                    filterRequest.getRoles(),
                    filterRequest.getCreatedFrom(),
                    filterRequest.getCreatedTo(),
                    filterRequest.getUpdatedFrom(),
                    filterRequest.getUpdatedTo(),
                    pageable
            );

            // Convert sang UserResponse
            return accountPage.map(this::convertToUserResponse);

        } catch (Exception e) {
            log.error("Error getting users with filters", e);
            throw new RuntimeException("Đã xảy ra lỗi khi lấy danh sách người dùng");
        }
    }

    private Sort createSort(String sortBy, String sortDirection) {
        // Validate sortBy
        String validSortBy;
        switch (sortBy.toLowerCase()) {
            case "username":
                validSortBy = "username";
                break;
            case "email":
                validSortBy = "email";
                break;
            case "createdat":
            case "created_at":
                validSortBy = "createdAt";
                break;
            case "updatedat":
            case "updated_at":
                validSortBy = "updatedAt";
                break;
            case "isactive":
            case "is_active":
                validSortBy = "isActive";
                break;
            default:
                validSortBy = "id";
        }

        // Validate sortDirection
        Sort.Direction direction = sortDirection.equalsIgnoreCase("asc") ?
                Sort.Direction.ASC : Sort.Direction.DESC;

        return Sort.by(direction, validSortBy);
    }

    @Override
    public void activateUser(Long userId) {
        log.info("Activating user with ID: {}", userId);
        updateUserStatus(userId, true);
    }

    @Override
    public void deactivateUser(Long userId) {
        log.info("Deactivating user with ID: {}", userId);
        updateUserStatus(userId, false);
    }

    private void updateUserStatus(Long userId, boolean isActive) {
        Account account = accountRepository.findById(userId)
                .orElseThrow(() -> new AccountNotFoundException("Không tìm thấy người dùng"));

        account.setIsActive(isActive);
        account.setUpdatedAt(LocalDateTime.now());
        accountRepository.save(account);
    }

    @Override
    public void changeUserPassword(Long userId, ChangePasswordRequest request) {
        log.info("Changing password for user with ID: {}", userId);

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new AuthenticationException("Mật khẩu xác nhận không khớp");
        }

        Account account = accountRepository.findById(userId)
                .orElseThrow(() -> new AccountNotFoundException("Không tìm thấy người dùng"));

        account.setPassword(passwordEncoder.encode(request.getNewPassword()));
        account.setUpdatedAt(LocalDateTime.now());
        accountRepository.save(account);

        log.info("Password changed successfully for user with ID: {}", userId);
    }

    @Override
    public void resetUserPassword(Long userId, String newPassword) {
        log.info("Resetting password for user with ID: {}", userId);

        Account account = accountRepository.findById(userId)
                .orElseThrow(() -> new AccountNotFoundException("Không tìm thấy người dùng"));

        account.setPassword(passwordEncoder.encode(newPassword));
        account.setUpdatedAt(LocalDateTime.now());
        accountRepository.save(account);

        log.info("Password reset successfully for user with ID: {}", userId);
    }

    @Override
    public List<RoleResponse> getAllRoles() {
        return roleRepository.findAll().stream()
                .map(this::convertToRoleResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void assignRolesToUser(Long userId, List<String> roleNames) {
        Account account = accountRepository.findById(userId)
                .orElseThrow(() -> new AccountNotFoundException("Không tìm thấy người dùng"));

        assignRolesToAccount(account, roleNames);
    }

    @Override
    public void removeRolesFromUser(Long userId, List<String> roleNames) {
        Account account = accountRepository.findById(userId)
                .orElseThrow(() -> new AccountNotFoundException("Không tìm thấy người dùng"));

        Set<UserRole> currentRoles = account.getUserRoles();
        Set<UserRole> rolesToRemove = currentRoles.stream()
                .filter(userRole -> roleNames.contains(userRole.getRole().getName()))
                .collect(Collectors.toSet());

        currentRoles.removeAll(rolesToRemove);
        account.setUpdatedAt(LocalDateTime.now());
        accountRepository.save(account);
    }

    @Override
    public long getTotalUsers() {
        return accountRepository.count();
    }

    @Override
    public long getActiveUsers() {
        return accountRepository.countByIsActive(true);
    }

    @Override
    public long getInactiveUsers() {
        return accountRepository.countByIsActive(false);
    }

    // Helper methods
    private void assignRolesToAccount(Account account, List<String> roleNames) {
        Set<UserRole> userRoles = new HashSet<>();
        
        for (String roleName : roleNames) {
            Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new RuntimeException("Role không tồn tại: " + roleName));
            
            UserRole userRole = new UserRole();
            userRole.setAccount(account);
            userRole.setRole(role);
            userRoles.add(userRole);
        }
        
        account.setUserRoles(userRoles);
        accountRepository.save(account);
    }

    private void updateUserRoles(Account account, List<String> roleNames) {
        // Xóa tất cả roles hiện tại
        account.getUserRoles().clear();
        
        // Gán roles mới
        assignRolesToAccount(account, roleNames);
    }

    private UserResponse convertToUserResponse(Account account) {
        List<String> roles = account.getUserRoles().stream()
                .map(userRole -> userRole.getRole().getName())
                .collect(Collectors.toList());

        return UserResponse.builder()
                .id(account.getId())
                .username(account.getUsername())
                .email(account.getEmail())
                .isActive(account.getIsActive())
                .roles(roles)
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }

    private RoleResponse convertToRoleResponse(Role role) {
        return RoleResponse.builder()
                .id(role.getId())
                .name(role.getName())
                .description(role.getDescription())
                .status(role.getStatus())
                .createdAt(role.getCreatedAt())
                .updatedAt(role.getUpdatedAt())
                .build();
    }
}
