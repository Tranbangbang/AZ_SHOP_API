package org.vn.az_shop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.vn.az_shop.configuration.AccountDetailsImpl;
import org.vn.az_shop.dto.request.ResetPasswordLoggedInRequest;
import org.vn.az_shop.dto.request.UpdateProfileRequest;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.dto.response.ProfileResponse;
import org.vn.az_shop.service.IAccountService;

@RestController
@RequestMapping("/api/profile")
@Tag(name = "Profile", description = "API quản lý thông tin cá nhân người dùng")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin(origins = {"http://localhost:5173", "https://localhost:5173", "http://46.250.228.124"}, allowCredentials = "true")
@Slf4j
public class ProfileController {

    @Autowired
    private IAccountService accountService;

    @GetMapping
    @Operation(summary = "Lấy thông tin profile", description = "Lấy thông tin cá nhân của người dùng đã đăng nhập")
    public ResponseEntity<ApiResponse<ProfileResponse>> getProfile() {
        try {
            Long userId = getCurrentUserId();
            ProfileResponse profile = accountService.getProfile(userId);
            return ResponseEntity.ok(ApiResponse.success(profile, "Lấy thông tin profile thành công"));
        } catch (Exception e) {
            log.error("Get profile failed", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping
    @Operation(summary = "Cập nhật profile", description = "Cập nhật thông tin cá nhân của người dùng đã đăng nhập")
    public ResponseEntity<ApiResponse<ProfileResponse>> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        try {
            Long userId = getCurrentUserId();
            ProfileResponse profile = accountService.updateProfile(userId, request);
            return ResponseEntity.ok(ApiResponse.success(profile, "Cập nhật profile thành công"));
        } catch (Exception e) {
            log.error("Update profile failed", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/change-password")
    @Operation(summary = "Đổi mật khẩu", description = "Đổi mật khẩu cho người dùng đã đăng nhập")
    public ResponseEntity<ApiResponse<Object>> changePassword(@Valid @RequestBody ResetPasswordLoggedInRequest request) {
        try {
            Long userId = getCurrentUserId();
            accountService.resetPasswordLoggedIn(userId, request);
            return ResponseEntity.ok(ApiResponse.success("Đổi mật khẩu thành công"));
        } catch (Exception e) {
            log.error("Change password failed", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || 
            !(authentication.getPrincipal() instanceof AccountDetailsImpl)) {
            throw new RuntimeException("Bạn cần đăng nhập để thực hiện chức năng này");
        }
        
        AccountDetailsImpl userDetails = (AccountDetailsImpl) authentication.getPrincipal();
        return userDetails.getAccount().getId();
    }
}
