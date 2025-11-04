package org.vn.az_shop.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.vn.az_shop.configuration.AccountDetailsImpl;
import org.vn.az_shop.configuration.jwtConfig.JwtProvider;
import org.vn.az_shop.dto.request.ForgotPasswordRequest;
import org.vn.az_shop.dto.request.LoginRequest;
import org.vn.az_shop.dto.request.RegisterRequest;
import org.vn.az_shop.dto.request.ResetPasswordRequest;
import org.vn.az_shop.dto.request.ResetPasswordLoggedInRequest;
import org.vn.az_shop.dto.request.UpdateProfileRequest;
import org.vn.az_shop.dto.response.LoginResponse;
import org.vn.az_shop.dto.response.ProfileResponse;
import org.vn.az_shop.dto.response.RegisterResponse;
import org.vn.az_shop.exception.AccountNotFoundException;
import org.vn.az_shop.exception.AuthenticationException;
import org.vn.az_shop.exception.InvalidTokenException;
import org.vn.az_shop.model.Account;
import org.vn.az_shop.model.Role;
import org.vn.az_shop.model.UserRole;
import org.vn.az_shop.repository.IAccountRepository;
import org.vn.az_shop.repository.IRoleRepository;
import org.vn.az_shop.service.IAccountService;
import org.vn.az_shop.service.IEmailService;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
@Service
@Slf4j
public class AccountServiceImpl implements IAccountService, UserDetailsService {

    @Autowired
    private IAccountRepository accountRepository;

    @Autowired
    private IRoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtProvider jwtProvider;

    @Autowired
    private IEmailService emailService;

    @Value("${jwt.JWT_EXPIRATION_ACCESS_TOKEN}")
    private long jwtExpirationAccessToken;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Tìm theo email vì username chính là email
        Optional<Account> accountOpt = accountRepository.findByEmail(username);
        if (accountOpt.isEmpty()) {
            accountOpt = accountRepository.findByUsername(username);
        }

        return new AccountDetailsImpl(accountOpt.orElseThrow(() ->
                new UsernameNotFoundException("User not found with email: " + username)));
    }

    @Override
    public RegisterResponse register(RegisterRequest registerRequest) {
        try {
            log.info("Processing registration request for email: {}", registerRequest.getEmail());

            // Kiểm tra mật khẩu xác nhận
            if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
                throw new AuthenticationException("Mật khẩu xác nhận không khớp");
            }

            // Kiểm tra email đã tồn tại chưa
            if (accountRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
                throw new AuthenticationException("Email đã được sử dụng");
            }

            // Kiểm tra username đã tồn tại chưa
            if (accountRepository.findByUsername(registerRequest.getUsername()).isPresent()) {
                throw new AuthenticationException("Tên người dùng đã được sử dụng");
            }

            // Tìm role USER
            Role userRole = roleRepository.findByName("USER")
                    .orElseThrow(() -> new RuntimeException("Role USER không tồn tại"));

            // Tạo account mới
            Account newAccount = Account.builder()
                    .username(registerRequest.getUsername())
                    .email(registerRequest.getEmail())
                    .password(passwordEncoder.encode(registerRequest.getPassword()))
                    .fullName(registerRequest.getFullName())
                    .isActive(true)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            // Lưu account
            Account savedAccount = accountRepository.save(newAccount);

            // Tạo UserRole
            UserRole newUserRole = new UserRole();
            newUserRole.setAccount(savedAccount);
            newUserRole.setRole(userRole);

            // Cập nhật userRoles cho account
            Set<UserRole> userRoles = new HashSet<>();
            userRoles.add(newUserRole);
            savedAccount.setUserRoles(userRoles);

            // Lưu lại account với userRoles
            accountRepository.save(savedAccount);

            log.info("Registration successful for email: {}", registerRequest.getEmail());

            return RegisterResponse.builder()
                    .userId(savedAccount.getId())
                    .username(savedAccount.getUsername())
                    .email(savedAccount.getEmail())
                    .isActive(savedAccount.getIsActive())
                    .createdAt(savedAccount.getCreatedAt())
                    .message("Đăng ký tài khoản thành công")
                    .build();

        } catch (AuthenticationException e) {
            log.error("Registration failed for email: {}", registerRequest.getEmail(), e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during registration for email: {}", registerRequest.getEmail(), e);
            throw new RuntimeException("Đã xảy ra lỗi trong quá trình đăng ký");
        }
    }

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        try {
            log.info("Attempting login for email: {}", loginRequest.getEmail());

            // Tìm account theo email
            Account account = accountRepository.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new AuthenticationException("Email hoặc mật khẩu không đúng"));

            // Kiểm tra account có active không
            if (!account.getIsActive()) {
                throw new AuthenticationException("Tài khoản đã bị vô hiệu hóa");
            }

            // Kiểm tra mật khẩu
            if (!passwordEncoder.matches(loginRequest.getPassword(), account.getPassword())) {
                throw new AuthenticationException("Email hoặc mật khẩu không đúng");
            }

            // Tạo access token (không cần refresh token nữa)
            String accessToken = jwtProvider.generateTokenByUsername(account.getEmail());

            // Lấy roles
            Set<UserRole> userRoles = account.getUserRoles();
            List<String> roles = userRoles.stream()
                    .map(userRole -> userRole.getRole().getName())
                    .collect(Collectors.toList());

            log.info("Login successful for email: {}", loginRequest.getEmail());

            return LoginResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(null) // Không sử dụng refresh token nữa
                    .tokenType("Bearer")
                    .userId(account.getId())
                    .email(account.getEmail())
                    .username(account.getUsername())
                    .roles(roles)
                    .expiresIn(jwtExpirationAccessToken)
                    .build();

        } catch (AuthenticationException e) {
            log.error("Authentication failed for email: {}", loginRequest.getEmail(), e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during login for email: {}", loginRequest.getEmail(), e);
            throw new AuthenticationException("Đã xảy ra lỗi trong quá trình đăng nhập");
        }
    }

    @Override
    public void logout(String token) {
        try {
            // Validate token
            if (!jwtProvider.validateAccessToken(token)) {
                throw new InvalidTokenException("Token không hợp lệ");
            }

            // Trong implementation đơn giản, chúng ta chỉ log logout
            // Trong thực tế có thể blacklist token hoặc lưu vào cache
            String email = jwtProvider.getEmailFromJWT(token);
            log.info("User logged out: {}", email);

        } catch (Exception e) {
            log.error("Error during logout", e);
            throw new InvalidTokenException("Lỗi trong quá trình đăng xuất");
        }
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest forgotPasswordRequest) {
        try {
            log.info("Processing forgot password request for email: {}", forgotPasswordRequest.getEmail());

            // Tìm account theo email
            Account account = accountRepository.findByEmail(forgotPasswordRequest.getEmail())
                    .orElseThrow(() -> new AccountNotFoundException("Không tìm thấy tài khoản với email này"));

            // Kiểm tra account có active không
            if (!account.getIsActive()) {
                throw new AuthenticationException("Tài khoản đã bị vô hiệu hóa");
            }

            // Tạo forgot password token
            String forgotPasswordToken = jwtProvider.generateForgotPasswordTokenByEmail(account.getEmail());

            // Lưu token vào database
            account.setForgotPasswordToken(forgotPasswordToken);
            account.setUpdatedAt(LocalDateTime.now());
            accountRepository.save(account);

            // Gửi email
            emailService.sendForgotPasswordEmail(account.getEmail(), forgotPasswordToken);

            log.info("Forgot password email sent successfully to: {}", forgotPasswordRequest.getEmail());

        } catch (AccountNotFoundException | AuthenticationException e) {
            log.error("Error processing forgot password request", e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during forgot password process", e);
            throw new RuntimeException("Đã xảy ra lỗi trong quá trình xử lý yêu cầu");
        }
    }

    @Override
    public void resetPassword(ResetPasswordRequest resetPasswordRequest) {
        try {
            log.info("Processing reset password request");
            log.debug("Token received: {}", resetPasswordRequest.getToken());

            // Validate token
            boolean isTokenValid = jwtProvider.validateForgotPasswordToken(resetPasswordRequest.getToken());
            log.debug("Token validation result: {}", isTokenValid);

            if (!isTokenValid) {
                log.error("Token validation failed");
                throw new InvalidTokenException("Token không hợp lệ hoặc đã hết hạn");
            }

            // Kiểm tra mật khẩu xác nhận
            if (!resetPasswordRequest.getNewPassword().equals(resetPasswordRequest.getConfirmPassword())) {
                throw new InvalidTokenException("Mật khẩu xác nhận không khớp");
            }

            // Lấy thông tin user từ token
            String email = jwtProvider.getEmailFromForgotPasswordToken(resetPasswordRequest.getToken());
            log.debug("Email extracted from token: {}", email);

            // Tìm account
            Account account = accountRepository.findByEmail(email)
                    .orElseThrow(() -> new AccountNotFoundException("Không tìm thấy tài khoản"));

            log.debug("Account found: {}", account.getEmail());
            log.debug("Token in database: {}", account.getForgotPasswordToken());
            log.debug("Token from request: {}", resetPasswordRequest.getToken());

            // Kiểm tra token trong database có khớp không
            if (account.getForgotPasswordToken() == null) {
                log.error("No forgot password token found in database for user: {}", email);
                throw new InvalidTokenException("Token không tồn tại hoặc đã được sử dụng");
            }

            if (!resetPasswordRequest.getToken().equals(account.getForgotPasswordToken())) {
                log.error("Token mismatch for user: {}", email);
                throw new InvalidTokenException("Token không hợp lệ");
            }

            // Cập nhật mật khẩu mới
            account.setPassword(passwordEncoder.encode(resetPasswordRequest.getNewPassword()));
            account.setForgotPasswordToken(null); // Xóa token đã sử dụng
            account.setUpdatedAt(LocalDateTime.now());
            accountRepository.save(account);

            log.info("Password reset successfully for email: {}", email);

        } catch (InvalidTokenException | AccountNotFoundException e) {
            log.error("Error during password reset", e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during password reset", e);
            throw new RuntimeException("Đã xảy ra lỗi trong quá trình đặt lại mật khẩu");
        }
    }

    @Override
    public void resetPasswordLoggedIn(Long userId, ResetPasswordLoggedInRequest request) {
        try {
            log.info("Processing reset password for logged in user with ID: {}", userId);

            // Kiểm tra mật khẩu xác nhận
            if (!request.getNewPassword().equals(request.getConfirmPassword())) {
                throw new AuthenticationException("Mật khẩu xác nhận không khớp");
            }

            // Tìm account theo userId
            Account account = accountRepository.findById(userId)
                    .orElseThrow(() -> new AccountNotFoundException("Không tìm thấy tài khoản"));

            // Kiểm tra account có active không
            if (!account.getIsActive()) {
                throw new AuthenticationException("Tài khoản đã bị vô hiệu hóa");
            }

            // Cập nhật mật khẩu mới
            account.setPassword(passwordEncoder.encode(request.getNewPassword()));
            account.setUpdatedAt(LocalDateTime.now());
            accountRepository.save(account);

            log.info("Password reset successfully for user with ID: {}", userId);

        } catch (AccountNotFoundException | AuthenticationException e) {
            log.error("Error resetting password for logged in user", e);
            throw e;
        } catch (Exception e) {
            log.error("Error resetting password for logged in user", e);
            throw new RuntimeException("Đã xảy ra lỗi trong quá trình đặt lại mật khẩu");
        }
    }

    @Override
    public ProfileResponse getProfile(Long userId) {
        try {
            log.info("Getting profile for user with ID: {}", userId);

            Account account = accountRepository.findById(userId)
                    .orElseThrow(() -> new AccountNotFoundException("Không tìm thấy tài khoản"));

            return convertToProfileResponse(account);

        } catch (AccountNotFoundException e) {
            log.error("Error getting profile", e);
            throw e;
        } catch (Exception e) {
            log.error("Error getting profile", e);
            throw new RuntimeException("Đã xảy ra lỗi khi lấy thông tin profile");
        }
    }

    @Override
    public ProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        try {
            log.info("Updating profile for user with ID: {}", userId);

            Account account = accountRepository.findById(userId)
                    .orElseThrow(() -> new AccountNotFoundException("Không tìm thấy tài khoản"));

            // Kiểm tra email đã tồn tại (trừ user hiện tại)
            if (!account.getEmail().equals(request.getEmail())) {
                accountRepository.findByEmail(request.getEmail())
                        .ifPresent(existingAccount -> {
                            if (!existingAccount.getId().equals(userId)) {
                                throw new AuthenticationException("Email đã được sử dụng");
                            }
                        });
            }

            // Kiểm tra username đã tồn tại (trừ user hiện tại)
            if (!account.getUsername().equals(request.getUsername())) {
                accountRepository.findByUsername(request.getUsername())
                        .ifPresent(existingAccount -> {
                            if (!existingAccount.getId().equals(userId)) {
                                throw new AuthenticationException("Tên người dùng đã được sử dụng");
                            }
                        });
            }

            // Cập nhật thông tin
            account.setUsername(request.getUsername());
            account.setEmail(request.getEmail());
            account.setFullName(request.getFullName());
            account.setPhoneNumber(request.getPhoneNumber());
            account.setAddress(request.getAddress());
            account.setUpdatedAt(LocalDateTime.now());

            Account updatedAccount = accountRepository.save(account);
            log.info("Profile updated successfully for user with ID: {}", userId);

            return convertToProfileResponse(updatedAccount);

        } catch (AccountNotFoundException | AuthenticationException e) {
            log.error("Error updating profile", e);
            throw e;
        } catch (Exception e) {
            log.error("Error updating profile", e);
            throw new RuntimeException("Đã xảy ra lỗi khi cập nhật profile");
        }
    }

    private ProfileResponse convertToProfileResponse(Account account) {
        List<String> roles = account.getUserRoles().stream()
                .map(userRole -> userRole.getRole().getName())
                .collect(Collectors.toList());

        return ProfileResponse.builder()
                .id(account.getId())
                .username(account.getUsername())
                .email(account.getEmail())
                .fullName(account.getFullName())
                .phoneNumber(account.getPhoneNumber())
                .address(account.getAddress())
                .isActive(account.getIsActive())
                .roles(roles)
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        try {
            log.info("Processing refresh token request");

            // Validate refresh token
            if (!jwtProvider.validateRefreshToken(refreshToken)) {
                throw new InvalidTokenException("Refresh token không hợp lệ hoặc đã hết hạn");
            }

            // Lấy thông tin user từ refresh token
            String email = jwtProvider.getEmailFromRefreshToken(refreshToken);

            // Tìm account
            Account account = accountRepository.findByEmail(email)
                    .orElseThrow(() -> new AccountNotFoundException("Không tìm thấy tài khoản"));

            // Kiểm tra account có active không
            if (!account.getIsActive()) {
                throw new AuthenticationException("Tài khoản đã bị vô hiệu hóa");
            }

            // Tạo access token mới
            String newAccessToken = jwtProvider.generateTokenByUsername(account.getEmail());

            // Lấy roles
            Set<UserRole> userRoles = account.getUserRoles();
            List<String> roles = userRoles.stream()
                    .map(userRole -> userRole.getRole().getName())
                    .collect(Collectors.toList());

            log.info("Refresh token successful for email: {}", email);

            return LoginResponse.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(refreshToken) // Giữ nguyên refresh token
                    .tokenType("Bearer")
                    .userId(account.getId())
                    .email(account.getEmail())
                    .username(account.getUsername())
                    .roles(roles)
                    .expiresIn(jwtExpirationAccessToken)
                    .build();

        } catch (InvalidTokenException | AccountNotFoundException | AuthenticationException e) {
            log.error("Error during refresh token", e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during refresh token", e);
            throw new RuntimeException("Đã xảy ra lỗi trong quá trình làm mới token");
        }
    }

}
