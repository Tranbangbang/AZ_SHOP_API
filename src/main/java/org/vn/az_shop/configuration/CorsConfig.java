package org.vn.az_shop.configuration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;
@Configuration
@Slf4j
public class CorsConfig {

    @Value("${cors.allowed-origins}")
    private String allowedOriginsString;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Parse allowed origins from properties
        String[] origins = allowedOriginsString.split(",");
        log.info("CORS allowed origins from properties: {}", Arrays.toString(origins));
        configuration.setAllowedOrigins(Arrays.asList(origins));

        // Also allow origin patterns for Vercel deployments
        List<String> patterns = Arrays.asList(
                "http://localhost:*",
                "https://localhost:*",
                "http://46.250.228.124",
                "https://api.azshop168.vn",
                "http://admin.azshop168.vn/",
                "https://admin.azshop168.vn/",
                "https://azshop168.vn/",
                "http://azshop168.vn/"
        );
        log.info("CORS allowed origin patterns: {}", patterns);
        configuration.setAllowedOriginPatterns(patterns);

        // Allow all HTTP methods
        configuration.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH", "HEAD"
        ));

        log.info("CORS Configuration - Methods: {}", configuration.getAllowedMethods());

        // Allow all headers
        configuration.setAllowedHeaders(Arrays.asList("*"));

        // Allow credentials (cookies, authorization headers)
        configuration.setAllowCredentials(true);

        // Cache preflight response for 1 hour
        configuration.setMaxAge(3600L);

        // Expose headers that frontend can access
        configuration.setExposedHeaders(Arrays.asList(
                "Authorization", "Content-Type", "X-Requested-With", "Accept",
                "Origin", "Access-Control-Request-Method", "Access-Control-Request-Headers",
                "Content-Security-Policy", "X-Content-Type-Options", "X-Frame-Options"
        ));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
