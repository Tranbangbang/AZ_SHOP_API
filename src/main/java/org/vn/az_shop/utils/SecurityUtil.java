package org.vn.az_shop.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.vn.az_shop.configuration.AccountDetailsImpl;

public class SecurityUtil {
    
    /**
     * Lấy thông tin user hiện tại từ Security Context
     */
    public static AccountDetailsImpl getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        
        Object principal = authentication.getPrincipal();
        
        if (principal instanceof AccountDetailsImpl) {
            return (AccountDetailsImpl) principal;
        }
        
        return null;
    }
    
    /**
     * Lấy ID của user hiện tại
     */
    public static Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() ||
                !(authentication.getPrincipal() instanceof AccountDetailsImpl)) {
            throw new RuntimeException("Bạn cần đăng nhập để thực hiện chức năng này");
        }

        AccountDetailsImpl userDetails = (AccountDetailsImpl) authentication.getPrincipal();
        return userDetails.getAccount().getId();
    }
    
    /**
     * Lấy username của user hiện tại
     */
    public static String getCurrentUsername() {
        AccountDetailsImpl currentUser = getCurrentUser();
        return currentUser != null ? currentUser.getUsername() : null;
    }
    
    /**
     * Lấy email của user hiện tại
     */
    public static String getCurrentUserEmail() {
        AccountDetailsImpl currentUser = getCurrentUser();
        return currentUser != null ? currentUser.getEmail() : null;
    }
    
    /**
     * Lấy full name của user hiện tại
     */
    public static String getCurrentUserFullName() {
        AccountDetailsImpl currentUser = getCurrentUser();
        return currentUser != null ? currentUser.getFullName() : null;
    }
    
    /**
     * Kiểm tra user hiện tại có role cụ thể không
     */
    public static boolean hasRole(String roleName) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + roleName));
    }
    
    /**
     * Kiểm tra user hiện tại có phải admin không
     */
    public static boolean isAdmin() {
        return hasRole("ADMIN");
    }
    
    /**
     * Kiểm tra user hiện tại có phải user thường không
     */
    public static boolean isUser() {
        return hasRole("USER");
    }
    
    /**
     * Kiểm tra user hiện tại có authenticated không
     */
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated() && 
               !(authentication.getPrincipal() instanceof String && 
                 "anonymousUser".equals(authentication.getPrincipal()));
    }
}
