package org.vn.az_shop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.vn.az_shop.dto.request.CreateProductRequest;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.dto.response.ProductResponse;
import org.vn.az_shop.model.Product;
import org.vn.az_shop.service.IProductService;
import org.vn.az_shop.utils.SecurityUtil;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/products")
@Tag(name = "Product Management", description = "APIs quản lý sản phẩm")
@PreAuthorize("hasAuthority('ADMIN')")
@Slf4j
public class ProductController {

    @Autowired
    private IProductService productService;

    @PostMapping
    @Operation(summary = "Tạo sản phẩm mới", description = "Tạo sản phẩm mới với thuộc tính - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody CreateProductRequest request) {
        try {
            Long userId = SecurityUtil.getCurrentUserId();
            ProductResponse response = productService.createProduct(request, userId);
            return ResponseEntity.ok(ApiResponse.success(response, "Tạo sản phẩm thành công"));
        } catch (Exception e) {
            log.error("Error creating product", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<String>> uploadProducts(@RequestParam("file") MultipartFile file) {
        try {
            // Gọi service để xử lý file Excel
            productService.uploadProductsFromExcel(file);
            return ResponseEntity.ok(ApiResponse.success("Upload sản phẩm thành công"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Lỗi khi tải lên sản phẩm từ Excel: " + e.getMessage()));
        }
    }

    @PutMapping("/{productId}")
    @Operation(summary = "Cập nhật sản phẩm", description = "Cập nhật thông tin sản phẩm - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody CreateProductRequest request) {
        try {
            Long userId = SecurityUtil.getCurrentUserId();
            ProductResponse response = productService.updateProduct(productId, request, userId);
            return ResponseEntity.ok(ApiResponse.success(response, "Cập nhật sản phẩm thành công"));
        } catch (Exception e) {
            log.error("Error updating product", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{productId}")
    @Operation(summary = "Xóa sản phẩm", description = "Xóa sản phẩm - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long productId) {
        try {
            productService.deleteProduct(productId);
            return ResponseEntity.ok(ApiResponse.success(null, "Xóa sản phẩm thành công"));
        } catch (Exception e) {
            log.error("Error deleting product", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{productId}")
    @Operation(summary = "Lấy thông tin sản phẩm", description = "Lấy thông tin chi tiết sản phẩm theo ID")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long productId) {
        try {
            ProductResponse response = productService.getProductById(productId);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thông tin sản phẩm thành công"));
        } catch (Exception e) {
            log.error("Error getting product", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/serial/{serialNumber}")
    @Operation(summary = "Lấy sản phẩm theo số seri", description = "Lấy thông tin sản phẩm theo số seri")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductBySerialNumber(@PathVariable String serialNumber) {
        try {
            ProductResponse response = productService.getProductBySerialNumber(serialNumber);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thông tin sản phẩm thành công"));
        } catch (Exception e) {
            log.error("Error getting product by serial", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    @Operation(summary = "Danh sách sản phẩm", description = "Lấy danh sách sản phẩm với phân trang và bộ lọc")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) Product.ProductStatus status,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<ProductResponse> response = productService.getProductsWithFilters(
                    keyword, categoryId, brandId, status, minPrice, maxPrice, pageable);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách sản phẩm thành công"));
        } catch (Exception e) {
            log.error("Error getting products", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/active")
    @Operation(summary = "Sản phẩm đang hoạt động", description = "Lấy danh sách sản phẩm đang hoạt động")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getActiveProducts() {
        try {
            List<ProductResponse> response = productService.getActiveProducts();
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách sản phẩm hoạt động thành công"));
        } catch (Exception e) {
            log.error("Error getting active products", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Sản phẩm theo danh mục", description = "Lấy danh sách sản phẩm theo danh mục")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<ProductResponse> response = productService.getProductsByCategory(categoryId, pageable);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy sản phẩm theo danh mục thành công"));
        } catch (Exception e) {
            log.error("Error getting products by category", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/brand/{brandId}")
    @Operation(summary = "Sản phẩm theo thương hiệu", description = "Lấy danh sách sản phẩm theo thương hiệu")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProductsByBrand(
            @PathVariable Long brandId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<ProductResponse> response = productService.getProductsByBrand(brandId, pageable);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy sản phẩm theo thương hiệu thành công"));
        } catch (Exception e) {
            log.error("Error getting products by brand", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{productId}/related")
    @Operation(summary = "Sản phẩm liên quan", description = "Lấy danh sách sản phẩm liên quan")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getRelatedProducts(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "5") int limit) {
        try {
            List<ProductResponse> response = productService.getRelatedProducts(productId, limit);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy sản phẩm liên quan thành công"));
        } catch (Exception e) {
            log.error("Error getting related products", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/featured")
    @Operation(summary = "Sản phẩm nổi bật", description = "Lấy danh sách sản phẩm nổi bật")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getFeaturedProducts() {
        try {
            List<ProductResponse> response = productService.getFeaturedProducts();
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy sản phẩm nổi bật thành công"));
        } catch (Exception e) {
            log.error("Error getting featured products", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/latest")
    @Operation(summary = "Sản phẩm mới nhất", description = "Lấy danh sách sản phẩm mới nhất")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getLatestProducts(
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<ProductResponse> response = productService.getLatestProducts(limit);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy sản phẩm mới nhất thành công"));
        } catch (Exception e) {
            log.error("Error getting latest products", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/most-viewed")
    @Operation(summary = "Sản phẩm xem nhiều", description = "Lấy danh sách sản phẩm được xem nhiều nhất")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getMostViewedProducts(
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<ProductResponse> response = productService.getMostViewedProducts(limit);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy sản phẩm xem nhiều thành công"));
        } catch (Exception e) {
            log.error("Error getting most viewed products", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/discount")
    @Operation(summary = "Sản phẩm giảm giá", description = "Lấy danh sách sản phẩm đang giảm giá")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsWithDiscount(
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<ProductResponse> response = productService.getProductsWithDiscount(limit);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy sản phẩm giảm giá thành công"));
        } catch (Exception e) {
            log.error("Error getting products with discount", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PatchMapping("/{productId}/toggle-status")
    @Operation(summary = "Thay đổi trạng thái sản phẩm", description = "Bật/tắt trạng thái hoạt động của sản phẩm")
    public ResponseEntity<ApiResponse<ProductResponse>> toggleProductStatus(@PathVariable Long productId) {
        try {
            Long userId = SecurityUtil.getCurrentUserId();
            ProductResponse response = productService.toggleProductStatus(productId, userId);
            return ResponseEntity.ok(ApiResponse.success(response, "Thay đổi trạng thái sản phẩm thành công"));
        } catch (Exception e) {
            log.error("Error toggling product status", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PatchMapping("/{productId}/toggle-featured")
    @Operation(summary = "Thay đổi trạng thái nổi bật", description = "Bật/tắt trạng thái nổi bật của sản phẩm")
    public ResponseEntity<ApiResponse<ProductResponse>> toggleFeaturedStatus(@PathVariable Long productId) {
        try {
            Long userId = SecurityUtil.getCurrentUserId();
            ProductResponse response = productService.toggleFeaturedStatus(productId, userId);
            return ResponseEntity.ok(ApiResponse.success(response, "Thay đổi trạng thái nổi bật thành công"));
        } catch (Exception e) {
            log.error("Error toggling featured status", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{productId}/view")
    @Operation(summary = "Tăng lượt xem", description = "Tăng số lượt xem sản phẩm")
    @PreAuthorize("permitAll()")
    public ResponseEntity<ApiResponse<Void>> incrementViewCount(@PathVariable Long productId) {
        try {
            productService.incrementViewCount(productId);
            return ResponseEntity.ok(ApiResponse.success(null, "Tăng lượt xem thành công"));
        } catch (Exception e) {
            log.error("Error incrementing view count", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/statistics")
    @Operation(summary = "Thống kê sản phẩm", description = "Lấy thống kê về sản phẩm")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProductStatistics() {
        try {
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalProducts", productService.getTotalProducts());
            statistics.put("activeProducts", productService.getActiveProductsCount());
            statistics.put("statusCount", productService.getProductCountByStatus());
            statistics.put("categoryCount", productService.getProductCountByCategory());
            statistics.put("brandCount", productService.getProductCountByBrand());
            
            return ResponseEntity.ok(ApiResponse.success(statistics, "Lấy thống kê sản phẩm thành công"));
        } catch (Exception e) {
            log.error("Error getting product statistics", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
