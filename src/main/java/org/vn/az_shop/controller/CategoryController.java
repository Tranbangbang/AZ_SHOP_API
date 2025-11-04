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
import org.vn.az_shop.dto.request.CreateCategoryRequest;
import org.vn.az_shop.dto.request.UpdateCategoryRequest;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.dto.response.CategoryResponse;
import org.vn.az_shop.service.ICategoryService;
import org.vn.az_shop.utils.SecurityUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/categories")
@Tag(name = "Category Management", description = "APIs quản lý danh mục sản phẩm")
@PreAuthorize("hasAuthority('ADMIN')")
@Slf4j
public class CategoryController {

    @Autowired
    private ICategoryService categoryService;

    @PostMapping
    @Operation(summary = "Tạo danh mục mới", description = "Tạo danh mục sản phẩm mới - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(
            @Valid @RequestBody CreateCategoryRequest request) {
        try {
            Long userId = SecurityUtil.getCurrentUserId();
            CategoryResponse response = categoryService.createCategory(request, userId);
            return ResponseEntity.ok(ApiResponse.success(response, "Tạo danh mục thành công"));
        } catch (Exception e) {
            log.error("Error creating category", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{categoryId}")
    @Operation(summary = "Cập nhật danh mục", description = "Cập nhật thông tin danh mục - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody UpdateCategoryRequest request) {
        try {
            Long userId = SecurityUtil.getCurrentUserId();
            CategoryResponse response = categoryService.updateCategory(categoryId, request, userId);
            return ResponseEntity.ok(ApiResponse.success(response, "Cập nhật danh mục thành công"));
        } catch (Exception e) {
            log.error("Error updating category", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{categoryId}")
    @Operation(summary = "Xóa danh mục", description = "Xóa danh mục sản phẩm - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long categoryId) {
        try {
            categoryService.deleteCategory(categoryId);
            return ResponseEntity.ok(ApiResponse.success(null, "Xóa danh mục thành công"));
        } catch (Exception e) {
            log.error("Error deleting category", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{categoryId}")
    @Operation(summary = "Lấy thông tin danh mục", description = "Lấy thông tin chi tiết danh mục theo ID")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategoryById(@PathVariable Long categoryId) {
        try {
            CategoryResponse response = categoryService.getCategoryById(categoryId);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thông tin danh mục thành công"));
        } catch (Exception e) {
            log.error("Error getting category", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    @Operation(summary = "Danh sách danh mục", description = "Lấy danh sách danh mục với phân trang và tìm kiếm")
    public ResponseEntity<ApiResponse<Page<CategoryResponse>>> getCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean isActive) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<CategoryResponse> response = categoryService.getCategoriesWithFilters(keyword, isActive, pageable);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách danh mục thành công"));
        } catch (Exception e) {
            log.error("Error getting categories", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

//    @GetMapping("/active")
//    @Operation(summary = "Danh mục đang hoạt động", description = "Lấy danh sách danh mục đang hoạt động")
//    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getActiveCategories() {
//        try {
//            List<CategoryResponse> response = categoryService.getActiveCategories();
//            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách danh mục hoạt động thành công"));
//        } catch (Exception e) {
//            log.error("Error getting active categories", e);
//            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
//        }
//    }

//    @GetMapping("/parents")
//    @Operation(summary = "Danh mục cha", description = "Lấy danh sách danh mục cha (không có parent)")
//    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getParentCategories() {
//        try {
//            List<CategoryResponse> response = categoryService.getParentCategories();
//            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách danh mục cha thành công"));
//        } catch (Exception e) {
//            log.error("Error getting parent categories", e);
//            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
//        }
//    }

    @GetMapping("/{parentId}/children")
    @Operation(summary = "Danh mục con", description = "Lấy danh sách danh mục con theo parent ID")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getChildCategories(@PathVariable Long parentId) {
        try {
            List<CategoryResponse> response = categoryService.getChildCategories(parentId);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách danh mục con thành công"));
        } catch (Exception e) {
            log.error("Error getting child categories", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PatchMapping("/{categoryId}/toggle-status")
    @Operation(summary = "Thay đổi trạng thái danh mục", description = "Bật/tắt trạng thái hoạt động của danh mục")
    public ResponseEntity<ApiResponse<CategoryResponse>> toggleCategoryStatus(@PathVariable Long categoryId) {
        try {
            Long userId = SecurityUtil.getCurrentUserId();
            CategoryResponse response = categoryService.toggleCategoryStatus(categoryId, userId);
            return ResponseEntity.ok(ApiResponse.success(response, "Thay đổi trạng thái danh mục thành công"));
        } catch (Exception e) {
            log.error("Error toggling category status", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

//    @PatchMapping("/{categoryId}/sort-order")
//    @Operation(summary = "Cập nhật thứ tự danh mục", description = "Cập nhật thứ tự sắp xếp danh mục")
//    public ResponseEntity<ApiResponse<Void>> updateCategorySortOrder(
//            @PathVariable Long categoryId,
//            @RequestParam Integer sortOrder) {
//        try {
//            Long userId = SecurityUtil.getCurrentUserId();
//            categoryService.updateCategorySortOrder(categoryId, sortOrder, userId);
//            return ResponseEntity.ok(ApiResponse.success(null, "Cập nhật thứ tự danh mục thành công"));
//        } catch (Exception e) {
//            log.error("Error updating category sort order", e);
//            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
//        }
//    }

    @GetMapping("/statistics")
    @Operation(summary = "Thống kê danh mục", description = "Lấy thống kê về danh mục")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCategoryStatistics() {
        try {
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalCategories", categoryService.getTotalCategories());
            statistics.put("activeCategories", categoryService.getActiveCategoriesCount());
            statistics.put("inactiveCategories", categoryService.getTotalCategories() - categoryService.getActiveCategoriesCount());
            
            return ResponseEntity.ok(ApiResponse.success(statistics, "Lấy thống kê danh mục thành công"));
        } catch (Exception e) {
            log.error("Error getting category statistics", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
