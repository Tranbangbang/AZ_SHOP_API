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
import org.vn.az_shop.dto.request.CreateBrandRequest;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.dto.response.BrandResponse;
import org.vn.az_shop.service.IBrandService;
import org.vn.az_shop.utils.SecurityUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/brands")
@Tag(name = "Brand Management", description = "APIs quản lý thương hiệu")
@PreAuthorize("hasAuthority('ADMIN')")
@Slf4j
public class BrandController {

    @Autowired
    private IBrandService brandService;

    @PostMapping
    @Operation(summary = "Tạo thương hiệu mới", description = "Tạo thương hiệu mới - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<BrandResponse>> createBrand(
            @Valid @RequestBody CreateBrandRequest request) {
        try {
            Long userId = SecurityUtil.getCurrentUserId();
            BrandResponse response = brandService.createBrand(request, userId);
            return ResponseEntity.ok(ApiResponse.success(response, "Tạo thương hiệu thành công"));
        } catch (Exception e) {
            log.error("Error creating brand", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{brandId}")
    @Operation(summary = "Cập nhật thương hiệu", description = "Cập nhật thông tin thương hiệu - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<BrandResponse>> updateBrand(
            @PathVariable Long brandId,
            @Valid @RequestBody CreateBrandRequest request) {
        try {
            Long userId = SecurityUtil.getCurrentUserId();
            BrandResponse response = brandService.updateBrand(brandId, request, userId);
            return ResponseEntity.ok(ApiResponse.success(response, "Cập nhật thương hiệu thành công"));
        } catch (Exception e) {
            log.error("Error updating brand", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{brandId}")
    @Operation(summary = "Xóa thương hiệu", description = "Xóa thương hiệu - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<Void>> deleteBrand(@PathVariable Long brandId) {
        try {
            brandService.deleteBrand(brandId);
            return ResponseEntity.ok(ApiResponse.success(null, "Xóa thương hiệu thành công"));
        } catch (Exception e) {
            log.error("Error deleting brand", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{brandId}")
    @Operation(summary = "Lấy thông tin thương hiệu", description = "Lấy thông tin chi tiết thương hiệu theo ID")
    public ResponseEntity<ApiResponse<BrandResponse>> getBrandById(@PathVariable Long brandId) {
        try {
            BrandResponse response = brandService.getBrandById(brandId);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thông tin thương hiệu thành công"));
        } catch (Exception e) {
            log.error("Error getting brand", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/slug/{slug}")
    @Operation(summary = "Lấy thương hiệu theo slug", description = "Lấy thông tin thương hiệu theo slug")
    public ResponseEntity<ApiResponse<BrandResponse>> getBrandBySlug(@PathVariable String slug) {
        try {
            BrandResponse response = brandService.getBrandBySlug(slug);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thông tin thương hiệu thành công"));
        } catch (Exception e) {
            log.error("Error getting brand by slug", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    @Operation(summary = "Danh sách thương hiệu", description = "Lấy danh sách thương hiệu với phân trang và tìm kiếm")
    public ResponseEntity<ApiResponse<Page<BrandResponse>>> getBrands(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean isActive) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<BrandResponse> response = brandService.getBrandsWithFilters(keyword, isActive, pageable);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách thương hiệu thành công"));
        } catch (Exception e) {
            log.error("Error getting brands", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/active")
    @Operation(summary = "Thương hiệu đang hoạt động", description = "Lấy danh sách thương hiệu đang hoạt động")
    public ResponseEntity<ApiResponse<List<BrandResponse>>> getActiveBrands() {
        try {
            List<BrandResponse> response = brandService.getActiveBrands();
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách thương hiệu hoạt động thành công"));
        } catch (Exception e) {
            log.error("Error getting active brands", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

//    @GetMapping("/all")
//    @Operation(summary = "Tất cả thương hiệu", description = "Lấy tất cả thương hiệu (không phân trang)")
//    public ResponseEntity<ApiResponse<List<BrandResponse>>> getAllBrands() {
//        try {
//            List<BrandResponse> response = brandService.getAllBrands();
//            return ResponseEntity.ok(ApiResponse.success(response, "Lấy tất cả thương hiệu thành công"));
//        } catch (Exception e) {
//            log.error("Error getting all brands", e);
//            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
//        }
//    }

    @PatchMapping("/{brandId}/toggle-status")
    @Operation(summary = "Thay đổi trạng thái thương hiệu", description = "Bật/tắt trạng thái hoạt động của thương hiệu")
    public ResponseEntity<ApiResponse<BrandResponse>> toggleBrandStatus(@PathVariable Long brandId) {
        try {
            Long userId = SecurityUtil.getCurrentUserId();
            BrandResponse response = brandService.toggleBrandStatus(brandId, userId);
            return ResponseEntity.ok(ApiResponse.success(response, "Thay đổi trạng thái thương hiệu thành công"));
        } catch (Exception e) {
            log.error("Error toggling brand status", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

//    @PatchMapping("/{brandId}/sort-order")
//    @Operation(summary = "Cập nhật thứ tự thương hiệu", description = "Cập nhật thứ tự sắp xếp thương hiệu")
//    public ResponseEntity<ApiResponse<Void>> updateBrandSortOrder(
//            @PathVariable Long brandId,
//            @RequestParam Integer sortOrder) {
//        try {
//            Long userId = SecurityUtil.getCurrentUserId();
//            brandService.updateBrandSortOrder(brandId, sortOrder, userId);
//            return ResponseEntity.ok(ApiResponse.success(null, "Cập nhật thứ tự thương hiệu thành công"));
//        } catch (Exception e) {
//            log.error("Error updating brand sort order", e);
//            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
//        }
//    }

    @GetMapping("/statistics")
    @Operation(summary = "Thống kê thương hiệu", description = "Lấy thống kê về thương hiệu")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBrandStatistics() {
        try {
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalBrands", brandService.getTotalBrands());
            statistics.put("activeBrands", brandService.getActiveBrandsCount());
            statistics.put("inactiveBrands", brandService.getTotalBrands() - brandService.getActiveBrandsCount());
            
            return ResponseEntity.ok(ApiResponse.success(statistics, "Lấy thống kê thương hiệu thành công"));
        } catch (Exception e) {
            log.error("Error getting brand statistics", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
