package org.vn.az_shop.configuration.jwtConfig;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.vn.az_shop.configuration.AccountDetailsImpl;
import org.vn.az_shop.enums.EnumAccountVerifyStatus;
import org.vn.az_shop.enums.EnumTokenType;
import org.vn.az_shop.model.Account;
import org.vn.az_shop.model.UserRole;
import org.vn.az_shop.repository.IAccountRepository;
import org.vn.az_shop.utils.DateConversion;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class JwtProvider {
    @Autowired
    private IAccountRepository accountRepository;

    @Value("${jwt.SECRET_ACCESS_TOKEN_KEY}")
    private String JWT_SECRET_ACCESS_TOKEN;

    @Value("${jwt.JWT_EXPIRATION_ACCESS_TOKEN}")
    private long JWT_EXPIRATION_ACCESS_TOKEN;

    @Value("${jwt.SECRET_REFRESH_TOKEN_KEY}")
    private String JWT_SECRET_REFRESH_TOKEN;

    @Value("${jwt.JWT_EXPIRATION_REFRESH_TOKEN}")
    private int JWT_EXPIRATION_REFRESH_TOKEN;

    @Getter
    @Value("${jwt.SECRET_FORGOT_PASSWORD_TOKEN_KEY}")
    private String JWT_SECRET_FORGOT_PASSWORD_TOKEN;

    @Getter
    @Value("${jwt.JWT_EXPIRATION_FORGOT_PASSWORD_TOKEN}")
    private int JWT_EXPIRATION_FORGOT_PASSWORD_TOKEN;

    public JwtProvider(IAccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public String generateToken(AccountDetailsImpl customDetailService) {
        return this.generateTokenByUsername(customDetailService.getUsername());
    }

    public String generateTokenByUsername(String Username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + JWT_EXPIRATION_ACCESS_TOKEN);
        Account account = accountRepository.findByEmail(Username).get();

        Set<UserRole> userRoles = account.getUserRoles();
        List<String> roles = userRoles.stream()
                .map(userRole -> userRole.getRole().getName())
                .collect(Collectors.toList());

        return Jwts.builder()
                .setSubject(Long.toString(account.getId()))
                .claim("userid", account.getId())
                .claim("email", account.getEmail())
                .claim("username", account.getUsername())
                .claim("roles", roles)
                .claim("token_type", EnumTokenType.AccessToken.getValue())
                .claim("account_status", EnumAccountVerifyStatus.Verified.getValue())
                .setExpiration(expiryDate)
                .setIssuedAt(new Date())
                .signWith(getSigningKey(JWT_SECRET_ACCESS_TOKEN), SignatureAlgorithm.HS512)
                .compact();
    }


    public String generateRefreshTokenByUsername(LocalDateTime iat, String Username) {

        Date iatDate = DateConversion.convertLocalDateTimeToDate(iat);

        Date expiryDate = new Date(iatDate.getTime() + JWT_EXPIRATION_REFRESH_TOKEN);

        Account account = accountRepository.findByUsername(Username).get();
        return Jwts.builder()
                .setSubject(Long.toString(account.getId()))
                .claim("userid", account.getId())
                .claim("email", account.getEmail())
                .claim("username", account.getUsername())
                .claim("token_type", EnumTokenType.RefreshToken.getValue())
                .claim("account_status", EnumAccountVerifyStatus.Verified.getValue())
                .setExpiration(expiryDate)
                .setIssuedAt(iatDate)
                .signWith(getSigningKey(JWT_SECRET_REFRESH_TOKEN), SignatureAlgorithm.HS512)
                .compact();
    }

    public String generateForgotPasswordTokenByEmail(String email) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + JWT_EXPIRATION_FORGOT_PASSWORD_TOKEN);
        Account account = accountRepository.findByEmail(email).orElseThrow(() ->
                new RuntimeException("Account not found with email: " + email));
        return Jwts.builder()
                .setSubject(Long.toString(account.getId()))
                .claim("userid", account.getId())
                .claim("email", account.getEmail())
                .claim("username", account.getUsername())
                .claim("token_type", EnumTokenType.ForgotPasswordToken.getValue())
                .claim("account_status", EnumAccountVerifyStatus.Verified.getValue())
                .setExpiration(expiryDate)
                .setIssuedAt(new Date())
                .signWith(getSigningKey(JWT_SECRET_FORGOT_PASSWORD_TOKEN), SignatureAlgorithm.HS512)
                .compact();
    }

    public String generateForgotPasswordTokenByUsername(String Username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + JWT_EXPIRATION_FORGOT_PASSWORD_TOKEN);
        Account account = accountRepository.findByUsername(Username).get();
        return Jwts.builder()
                .setSubject(Long.toString(account.getId()))
                .claim("userid", account.getId())
                .claim("email", account.getEmail())
                .claim("username", account.getUsername())
                .claim("token_type", EnumTokenType.ForgotPasswordToken.getValue())
                .claim("account_status", EnumAccountVerifyStatus.Verified.getValue())
                .setExpiration(expiryDate)
                .setIssuedAt(new Date())
                .signWith(getSigningKey(JWT_SECRET_FORGOT_PASSWORD_TOKEN), SignatureAlgorithm.HS512)
                .compact();
    }
    public Long getUserIdFromJWT(String token) {
        Claims claims = getClaimsFromToken(token, JWT_SECRET_ACCESS_TOKEN);
        return Long.parseLong(claims.getSubject());
    }

    public String getEmailFromJWT(String token) {
        Claims claims = getClaimsFromToken(token, JWT_SECRET_ACCESS_TOKEN);
        return claims.get("email", String.class);
    }

    public <T> T getKeyByValueFromJWT(String jwtSecretKey, String key, String token, Class<T> clazz) {
        Claims claims = getClaimsFromToken(token, jwtSecretKey);
        return claims.get(key, clazz);
    }

    public String getUsernameContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            return authentication.getName();
        }
        return null;
    }

    public String getEmailContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            AccountDetailsImpl accountDetails = (AccountDetailsImpl) authentication.getPrincipal();
            return accountDetails.getEmail();
        }
        return null;
    }


    public String getUsernameFromJwt(String token) {
        Claims claims = getClaimsFromToken(token, JWT_SECRET_ACCESS_TOKEN);
        return claims.get("username", String.class);
    }

    // Validate access token
    public boolean validateAccessToken(String token) {
        try {
            getClaimsFromToken(token, JWT_SECRET_ACCESS_TOKEN);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Validate refresh token
    public boolean validateRefreshToken(String token) {
        try {
            getClaimsFromToken(token, JWT_SECRET_REFRESH_TOKEN);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Validate forgot password token
    public boolean validateForgotPasswordToken(String token) {
        try {
            getClaimsFromToken(token, JWT_SECRET_FORGOT_PASSWORD_TOKEN);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Get user ID from forgot password token
    public Long getUserIdFromForgotPasswordToken(String token) {
        Claims claims = getClaimsFromToken(token, JWT_SECRET_FORGOT_PASSWORD_TOKEN);
        return Long.parseLong(claims.getSubject());
    }

    // Get email from forgot password token
    public String getEmailFromForgotPasswordToken(String token) {
        Claims claims = getClaimsFromToken(token, JWT_SECRET_FORGOT_PASSWORD_TOKEN);
        return claims.get("email", String.class);
    }

    // Get user ID from refresh token
    public Long getUserIdFromRefreshToken(String token) {
        Claims claims = getClaimsFromToken(token, JWT_SECRET_REFRESH_TOKEN);
        return Long.parseLong(claims.getSubject());
    }

    // Get email from refresh token
    public String getEmailFromRefreshToken(String token) {
        Claims claims = getClaimsFromToken(token, JWT_SECRET_REFRESH_TOKEN);
        return claims.get("email", String.class);
    }

    private SecretKey getSigningKey(String secret) {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    private Claims getClaimsFromToken(String token, String secret) {
        return Jwts.parser()
                .verifyWith(getSigningKey(secret))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

}
