package org.vn.az_shop.configuration;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Order(2)
@Slf4j
public class SecurityHeadersFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String origin = httpRequest.getHeader("Origin");
        
        // Add security headers
        if (origin != null && (origin.contains("vercel.app") || origin.contains("localhost"))) {
            // For development/staging - more permissive
            httpResponse.setHeader("Content-Security-Policy", 
                "default-src 'self' 'unsafe-inline' 'unsafe-eval' *; " +
                "connect-src 'self' http: https: ws: wss:; " +
                "img-src 'self' data: http: https:; " +
                "script-src 'self' 'unsafe-inline' 'unsafe-eval' *; " +
                "style-src 'self' 'unsafe-inline' *;");
        }
        
        // Add other security headers
        httpResponse.setHeader("X-Content-Type-Options", "nosniff");
        httpResponse.setHeader("X-Frame-Options", "SAMEORIGIN");
        httpResponse.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        
        // Log for debugging
        log.debug("Security headers added for origin: {}", origin);
        
        chain.doFilter(request, response);
    }
}
