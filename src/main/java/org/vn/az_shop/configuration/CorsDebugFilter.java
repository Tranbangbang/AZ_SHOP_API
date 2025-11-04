package org.vn.az_shop.configuration;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Order(1)
@Slf4j
public class CorsDebugFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String origin = httpRequest.getHeader("Origin");
        String method = httpRequest.getMethod();
        String requestURI = httpRequest.getRequestURI();
        
        log.info("CORS Debug - Method: {}, URI: {}, Origin: {}", method, requestURI, origin);
        
        // Log all CORS related headers
        String accessControlRequestMethod = httpRequest.getHeader("Access-Control-Request-Method");
        String accessControlRequestHeaders = httpRequest.getHeader("Access-Control-Request-Headers");
        
        if (accessControlRequestMethod != null) {
            log.info("CORS Preflight - Request Method: {}, Request Headers: {}", 
                    accessControlRequestMethod, accessControlRequestHeaders);
        }
        
        // Continue with the filter chain
        chain.doFilter(request, response);
        
        // Log response headers
        String accessControlAllowOrigin = httpResponse.getHeader("Access-Control-Allow-Origin");
        String accessControlAllowMethods = httpResponse.getHeader("Access-Control-Allow-Methods");
        String accessControlAllowHeaders = httpResponse.getHeader("Access-Control-Allow-Headers");
        
        log.info("CORS Response - Allow-Origin: {}, Allow-Methods: {}, Allow-Headers: {}", 
                accessControlAllowOrigin, accessControlAllowMethods, accessControlAllowHeaders);
    }
}
