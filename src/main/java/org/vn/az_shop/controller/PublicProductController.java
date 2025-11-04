package org.vn.az_shop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.dto.response.CategoryResponse;
import org.vn.az_shop.dto.response.ProductResponse;
import org.vn.az_shop.model.Product;
import org.vn.az_shop.service.ICategoryService;
import org.vn.az_shop.service.IProductService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/public")
@Tag(name = "Public APIs", description = "APIs khách hàng")
@Slf4j
public class PublicProductController {

    @Autowired
    private IProductService productService;

    @Autowired
    private ICategoryService categoryService;

    @GetMapping("/suggest")
    @Operation(summary = "Gợi ý tên sản phẩm", description = "Nhập từ khóa, trả về danh sách tên sản phẩm gợi ý")
    public ResponseEntity<ApiResponse<List<String>>> suggestProducts(
            @RequestParam("keyword") String keyword) {
        try {
            List<String> suggestions = productService.suggestProductNames(keyword);
            return ResponseEntity.ok(ApiResponse.success(suggestions, "Gợi ý sản phẩm thành công"));
        } catch (Exception e) {
            log.error("Error suggesting products", e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Không thể lấy gợi ý sản phẩm"));
        }
    }


    @GetMapping("/products")
    @Operation(summary = "Danh sách sản phẩm công khai", description = "Lấy danh sách sản phẩm cho khách hàng với bộ lọc nâng cao")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getPublicProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean isFeatured,
            @RequestParam(required = false) Boolean isLatest,
            // Fixed attributes filters
            @RequestParam(required = false) String screenSize,
            @RequestParam(required = false) String caseMaterial,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) String version,
            @RequestParam(required = false) String modelV1,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = Sort.by(sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<ProductResponse> response = productService.getPublicProductsWithAdvancedFilters(
                    keyword, categoryId, brandId, minPrice, maxPrice, isFeatured, isLatest,
                    screenSize, caseMaterial, color, version, modelV1, pageable);

            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách sản phẩm thành công"));
        } catch (Exception e) {
            log.error("Error getting public products", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }


    @GetMapping("/productsV1")
    @Operation(summary = "Danh sách sản phẩm công khai", description = "Lấy danh sách sản phẩm cho khách hàng với bộ lọc nâng cao")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getPublicProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean isFeatured,
            @RequestParam(required = false) Boolean isLatest,
            // Fixed attributes filters
            @RequestParam(required = false) List<String> screenSize,  // Chuyển sang List
            @RequestParam(required = false) List<String> caseMaterial,  // Chuyển sang List
            @RequestParam(required = false) List<String> color,  // Chuyển sang List
            @RequestParam(required = false) List<String> version,  // Chuyển sang List
            @RequestParam(required = false) List<String> modelV1,  // Chuyển sang List
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = Sort.by(sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<ProductResponse> response = productService.getPublicProductsWithAdvancedFiltersV1(
                    keyword, categoryId, brandId, minPrice, maxPrice, isFeatured, isLatest,
                    screenSize, caseMaterial, color, version, modelV1, pageable);

            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách sản phẩm thành công"));
        } catch (Exception e) {
            log.error("Error getting public products", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }


    @GetMapping("/products/{productId}")
    @Operation(summary = "Chi tiết sản phẩm", description = "Lấy thông tin chi tiết sản phẩm")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductDetail(@PathVariable Long productId) {
        try {
            ProductResponse response = productService.getProductById(productId);
            
            // Chỉ trả về sản phẩm ACTIVE
            if (response.getStatus() != Product.ProductStatus.ACTIVE) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Sản phẩm không khả dụng"));
            }
            
            // Tăng lượt xem
            productService.incrementViewCount(productId);
            
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thông tin sản phẩm thành công"));
        } catch (Exception e) {
            log.error("Error getting product detail", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/products/serial/{serialNumber}")
    @Operation(summary = "Sản phẩm theo số seri", description = "Lấy sản phẩm theo số seri")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductBySerial(@PathVariable String serialNumber) {
        try {
            ProductResponse response = productService.getProductBySerialNumber(serialNumber);
            
            // Chỉ trả về sản phẩm ACTIVE
            if (response.getStatus() != Product.ProductStatus.ACTIVE) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Sản phẩm không khả dụng"));
            }
            
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thông tin sản phẩm thành công"));
        } catch (Exception e) {
            log.error("Error getting product by serial", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/products/category/{categoryId}")
    @Operation(summary = "Sản phẩm theo danh mục", description = "Lấy sản phẩm theo danh mục")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<ProductResponse> response = productService.getProductsByCategory(categoryId, pageable);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy sản phẩm theo danh mục thành công"));
        } catch (Exception e) {
            log.error("Error getting products by category", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/products/brand/{brandId}")
    @Operation(summary = "Sản phẩm theo thương hiệu", description = "Lấy sản phẩm theo thương hiệu")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProductsByBrand(
            @PathVariable Long brandId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<ProductResponse> response = productService.getProductsByBrand(brandId, pageable);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy sản phẩm theo thương hiệu thành công"));
        } catch (Exception e) {
            log.error("Error getting products by brand", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/products/{productId}/related")
    @Operation(summary = "Sản phẩm liên quan", description = "Lấy sản phẩm liên quan")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getRelatedProducts(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "6") int limit) {
        try {
            List<ProductResponse> response = productService.getRelatedProducts(productId, limit);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy sản phẩm liên quan thành công"));
        } catch (Exception e) {
            log.error("Error getting related products", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/products/featured")
    @Operation(summary = "Sản phẩm nổi bật", description = "Lấy sản phẩm nổi bật")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getFeaturedProducts() {
        try {
            List<ProductResponse> response = productService.getFeaturedProducts();
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy sản phẩm nổi bật thành công"));
        } catch (Exception e) {
            log.error("Error getting featured products", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }


    @GetMapping("/products/most-viewed")
    @Operation(summary = "Sản phẩm xem nhiều", description = "Lấy sản phẩm được xem nhiều nhất")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getMostViewedProducts(
            @RequestParam(defaultValue = "12") int limit) {
        try {
            List<ProductResponse> response = productService.getMostViewedProducts(limit);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy sản phẩm xem nhiều thành công"));
        } catch (Exception e) {
            log.error("Error getting most viewed products", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/products/discount")
    @Operation(summary = "Sản phẩm giảm giá", description = "Lấy sản phẩm đang giảm giá")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsWithDiscount(
            @RequestParam(defaultValue = "12") int limit) {
        try {
            List<ProductResponse> response = productService.getProductsWithDiscount(limit);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy sản phẩm giảm giá thành công"));
        } catch (Exception e) {
            log.error("Error getting products with discount", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/categories")
    @Operation(summary = "Danh sách danh mục", description = "Lấy danh sách danh mục hoạt động")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getActiveCategories() {
        try {
            List<CategoryResponse> response = categoryService.getActiveCategories();
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách danh mục thành công"));
        } catch (Exception e) {
            log.error("Error getting active categories", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/categories/parents")
    @Operation(summary = "Danh mục cha", description = "Lấy danh sách danh mục cha")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getParentCategories() {
        try {
            List<CategoryResponse> response = categoryService.getParentCategories();
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách danh mục cha thành công"));
        } catch (Exception e) {
            log.error("Error getting parent categories", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/categories/{parentId}/children")
    @Operation(summary = "Danh mục con", description = "Lấy danh sách danh mục con")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getChildCategories(@PathVariable Long parentId) {
        try {
            List<CategoryResponse> response = categoryService.getChildCategories(parentId);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách danh mục con thành công"));
        } catch (Exception e) {
            log.error("Error getting child categories", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/products/apple-watch")
    @Operation(summary = "Apple Watch theo phân loại", description = "Lấy Apple Watch theo loại: 1=Thời trang, 2=Thể thao")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getAppleWatchByType(
            @RequestParam int type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            if (type != 1 && type != 2) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Type phải là 1 (Thời trang) hoặc 2 (Thể thao)"));
            }

            Sort sort = Sort.by(sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<ProductResponse> response = productService.getAppleWatchByType(type, pageable);

            String typeName = type == 1 ? "Thời trang" : "Thể thao";
            return ResponseEntity.ok(ApiResponse.success(response,
                "Lấy Apple Watch " + typeName + " thành công"));
        } catch (Exception e) {
            log.error("Error getting Apple Watch by type", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
