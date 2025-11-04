package org.vn.az_shop.service;

import org.vn.az_shop.dto.request.ForgotPasswordRequest;
import org.vn.az_shop.dto.request.LoginRequest;
import org.vn.az_shop.dto.request.RegisterRequest;
import org.vn.az_shop.dto.request.ResetPasswordRequest;
import org.vn.az_shop.dto.request.ResetPasswordLoggedInRequest;
import org.vn.az_shop.dto.request.UpdateProfileRequest;
import org.vn.az_shop.dto.response.LoginResponse;
import org.vn.az_shop.dto.response.ProfileResponse;
import org.vn.az_shop.dto.response.RegisterResponse;

public interface IAccountService {

    RegisterResponse register(RegisterRequest registerRequest);

    LoginResponse login(LoginRequest loginRequest);

    void logout(String token);

    void forgotPassword(ForgotPasswordRequest forgotPasswordRequest);

    void resetPassword(ResetPasswordRequest resetPasswordRequest);

    void resetPasswordLoggedIn(Long userId, ResetPasswordLoggedInRequest request);

    ProfileResponse getProfile(Long userId);

    ProfileResponse updateProfile(Long userId, UpdateProfileRequest request);

    LoginResponse refreshToken(String refreshToken);
}
