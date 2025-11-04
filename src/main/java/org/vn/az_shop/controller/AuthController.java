package org.vn.az_shop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.vn.az_shop.configuration.AccountDetailsImpl;
import org.vn.az_shop.dto.request.ForgotPasswordRequest;
import org.vn.az_shop.dto.request.LoginRequest;
import org.vn.az_shop.dto.request.RegisterRequest;
import org.vn.az_shop.dto.request.ResetPasswordRequest;
import org.vn.az_shop.dto.request.ResetPasswordLoggedInRequest;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.dto.response.LoginResponse;
import org.vn.az_shop.dto.response.RegisterResponse;
import org.vn.az_shop.service.IAccountService;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "API xác thực người dùng")
@CrossOrigin(origins = {"http://localhost:5173",  "http://admin.azshop168.vn/",
        "http://azshop168.vn/", "https://admin.azshop168.vn/",
        "https://azshop168.vn/","http://46.250.228.124"}, allowCredentials = "true")
@Slf4j
public class AuthController {
    
    @Autowired
    private IAccountService accountService;

    @PostMapping("/register")
    @Operation(summary = "Đăng ký tài khoản", description = "Đăng ký tài khoản mới")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            RegisterResponse registerResponse = accountService.register(registerRequest);
            return ResponseEntity.ok(ApiResponse.success(registerResponse, "Đăng ký tài khoản thành công"));
        } catch (Exception e) {
            log.error("Registration failed for email: {}", registerRequest.getEmail(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/login")
    @Operation(summary = "Đăng nhập", description = "Đăng nhập bằng email và mật khẩu")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse loginResponse = accountService.login(loginRequest);
            return ResponseEntity.ok(ApiResponse.success(loginResponse, "Đăng nhập thành công"));
        } catch (Exception e) {
            log.error("Login failed for email: {}", loginRequest.getEmail(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/logout")
    @Operation(summary = "Đăng xuất", description = "Đăng xuất khỏi hệ thống")
    public ResponseEntity<ApiResponse<Object>> logout(HttpServletRequest request) {
        try {
            String token = getJwtFromRequest(request);
            if (token == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Token không được tìm thấy"));
            }
            
            accountService.logout(token);
            return ResponseEntity.ok(ApiResponse.success("Đăng xuất thành công"));
        } catch (Exception e) {
            log.error("Logout failed", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/forgot-password")
    @Operation(summary = "Quên mật khẩu", description = "Gửi email đặt lại mật khẩu")
    public ResponseEntity<ApiResponse<Object>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest forgotPasswordRequest) {
        try {
            accountService.forgotPassword(forgotPasswordRequest);
            return ResponseEntity.ok(ApiResponse.success("Email đặt lại mật khẩu đã được gửi"));
        } catch (Exception e) {
            log.error("Forgot password failed for email: {}", forgotPasswordRequest.getEmail(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/reset-password")
    @Operation(summary = "Đặt lại mật khẩu", description = "Đặt lại mật khẩu bằng token")
    public ResponseEntity<ApiResponse<Object>> resetPassword(@Valid @RequestBody ResetPasswordRequest resetPasswordRequest) {
        try {
            accountService.resetPassword(resetPasswordRequest);
            return ResponseEntity.ok(ApiResponse.success("Đặt lại mật khẩu thành công"));
        } catch (Exception e) {
            log.error("Reset password failed", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/reset-password")
    @Operation(summary = "Trang đặt lại mật khẩu", description = "Redirect đến trang đặt lại mật khẩu với token")
    public ResponseEntity<ApiResponse<Object>> resetPasswordPage(@RequestParam String token) {
        try {
            // Trong thực tế, endpoint này sẽ redirect đến frontend page
            // Ở đây chỉ trả về thông tin token để frontend xử lý
            return ResponseEntity.ok(ApiResponse.success(token, "Token hợp lệ, có thể đặt lại mật khẩu"));
        } catch (Exception e) {
            log.error("Reset password page access failed", e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Token không hợp lệ"));
        }
    }
    
    @PostMapping("/refresh-token")
    @Operation(summary = "Làm mới token", description = "Tạo access token mới từ refresh token")
    public ResponseEntity<ApiResponse<LoginResponse>> refreshToken(@RequestParam String refreshToken) {
        try {
            LoginResponse loginResponse = accountService.refreshToken(refreshToken);
            return ResponseEntity.ok(ApiResponse.success(loginResponse, "Làm mới token thành công"));
        } catch (Exception e) {
            log.error("Refresh token failed", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/reset-password-logged-in")
    @Operation(summary = "Đổi mật khẩu khi đã đăng nhập", description = "Đổi mật khẩu cho người dùng đã đăng nhập")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<Object>> resetPasswordLoggedIn(@Valid @RequestBody ResetPasswordLoggedInRequest request) {
        try {
            // Lấy thông tin user từ Security Context
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() ||
                !(authentication.getPrincipal() instanceof AccountDetailsImpl)) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Bạn cần đăng nhập để thực hiện chức năng này"));
            }

            AccountDetailsImpl userDetails = (AccountDetailsImpl) authentication.getPrincipal();
            Long userId = userDetails.getAccount().getId();

            accountService.resetPasswordLoggedIn(userId, request);
            return ResponseEntity.ok(ApiResponse.success("Đổi mật khẩu thành công"));
        } catch (Exception e) {
            log.error("Reset password logged in failed", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/cors-test")
    @Operation(summary = "Test CORS", description = "Endpoint để test CORS configuration")
    public ResponseEntity<ApiResponse<Object>> corsTest(HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        String userAgent = request.getHeader("User-Agent");

        log.info("CORS Test - Origin: {}, User-Agent: {}", origin, userAgent);

        Map<String, String> info = new HashMap<>();
        info.put("origin", origin);
        info.put("userAgent", userAgent);
        info.put("serverTime", LocalDateTime.now().toString());
        info.put("message", "CORS test successful");

        return ResponseEntity.ok(ApiResponse.success(info, "CORS test thành công"));
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return null;
    }
}
