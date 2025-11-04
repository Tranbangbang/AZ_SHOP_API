package org.vn.az_shop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.dto.response.GlobalSearchResponse;
import org.vn.az_shop.service.IGlobalSearchService;

@RestController
@RequestMapping("/api/admin/search")
@Tag(name = "Global Search", description = "API tìm kiếm toàn cục dành cho Admin")
@PreAuthorize("hasAuthority('ADMIN')")
@Slf4j
public class GlobalSearchController {

    @Autowired
    private IGlobalSearchService globalSearchService;

    @GetMapping
    @Operation(summary = "Tìm kiếm toàn cục", 
               description = "Tìm kiếm tất cả thông tin trong hệ thống - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<GlobalSearchResponse>> globalSearch(
            @Parameter(description = "Từ khóa tìm kiếm", required = true)
            @RequestParam String query,
            
            @Parameter(description = "Giới hạn số kết quả mỗi loại (mặc định: 10)")
            @RequestParam(defaultValue = "10") Integer limit) {
        try {
            log.info("Global search request - Query: '{}', Limit: {}", query, limit);
            
            // Validate input
            if (query == null || query.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Từ khóa tìm kiếm không được để trống"));
            }
            
            if (limit <= 0 || limit > 50) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Giới hạn kết quả phải từ 1 đến 50"));
            }
            
            GlobalSearchResponse response = globalSearchService.globalSearch(query.trim(), limit);
            
            String message = String.format("Tìm thấy %d kết quả cho từ khóa '%s' trong %dms", 
                response.getTotalResults(), response.getQuery(), response.getSearchTime());
            
            return ResponseEntity.ok(ApiResponse.success(response, message));
            
        } catch (Exception e) {
            log.error("Error in global search", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/filter")
    @Operation(summary = "Tìm kiếm với bộ lọc", 
               description = "Tìm kiếm với bộ lọc theo loại dữ liệu - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<GlobalSearchResponse>> globalSearchWithFilter(
            @Parameter(description = "Từ khóa tìm kiếm", required = true)
            @RequestParam String query,
            
            @Parameter(description = "Các loại cần tìm: products, orders, expenses, categories, brands, customers, users")
            @RequestParam(required = false) String[] types,
            
            @Parameter(description = "Giới hạn số kết quả mỗi loại (mặc định: 10)")
            @RequestParam(defaultValue = "10") Integer limit) {
        try {
            log.info("Global search with filter - Query: '{}', Types: {}, Limit: {}", 
                query, types != null ? String.join(",", types) : "all", limit);
            
            // Validate input
            if (query == null || query.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Từ khóa tìm kiếm không được để trống"));
            }
            
            if (limit <= 0 || limit > 50) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Giới hạn kết quả phải từ 1 đến 50"));
            }
            
            // Validate types
            if (types != null && types.length > 0) {
                String[] validTypes = {"products", "orders", "expenses", "categories", "brands", "customers", "users"};
                for (String type : types) {
                    boolean isValid = false;
                    for (String validType : validTypes) {
                        if (validType.equals(type)) {
                            isValid = true;
                            break;
                        }
                    }
                    if (!isValid) {
                        return ResponseEntity.badRequest().body(
                            ApiResponse.error("Loại tìm kiếm không hợp lệ: " + type));
                    }
                }
            }
            
            GlobalSearchResponse response = globalSearchService.globalSearchWithFilter(query.trim(), types, limit);
            
            String typeFilter = types != null && types.length > 0 ? 
                " trong " + String.join(", ", types) : "";
            String message = String.format("Tìm thấy %d kết quả cho từ khóa '%s'%s trong %dms", 
                response.getTotalResults(), response.getQuery(), typeFilter, response.getSearchTime());
            
            return ResponseEntity.ok(ApiResponse.success(response, message));
            
        } catch (Exception e) {
            log.error("Error in global search with filter", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/suggestions")
    @Operation(summary = "Gợi ý tìm kiếm", 
               description = "Lấy gợi ý tìm kiếm dựa trên từ khóa - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<GlobalSearchResponse>> getSearchSuggestions(
            @Parameter(description = "Từ khóa tìm kiếm", required = true)
            @RequestParam String query) {
        try {
            log.info("Search suggestions request - Query: '{}'", query);
            
            // Validate input
            if (query == null || query.trim().isEmpty() || query.trim().length() < 2) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Từ khóa tìm kiếm phải có ít nhất 2 ký tự"));
            }
            
            // Get suggestions with limit 5 for each type
            GlobalSearchResponse response = globalSearchService.globalSearch(query.trim(), 5);
            
            String message = String.format("Tìm thấy %d gợi ý cho từ khóa '%s'", 
                response.getTotalResults(), response.getQuery());
            
            return ResponseEntity.ok(ApiResponse.success(response, message));
            
        } catch (Exception e) {
            log.error("Error getting search suggestions", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/quick")
    @Operation(summary = "Tìm kiếm nhanh", 
               description = "Tìm kiếm nhanh với kết quả giới hạn - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<GlobalSearchResponse>> quickSearch(
            @Parameter(description = "Từ khóa tìm kiếm", required = true)
            @RequestParam String query) {
        try {
            log.info("Quick search request - Query: '{}'", query);
            
            // Validate input
            if (query == null || query.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Từ khóa tìm kiếm không được để trống"));
            }
            
            // Quick search with limit 3 for each type
            GlobalSearchResponse response = globalSearchService.globalSearch(query.trim(), 3);
            
            String message = String.format("Tìm kiếm nhanh: %d kết quả cho '%s'", 
                response.getTotalResults(), response.getQuery());
            
            return ResponseEntity.ok(ApiResponse.success(response, message));
            
        } catch (Exception e) {
            log.error("Error in quick search", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
