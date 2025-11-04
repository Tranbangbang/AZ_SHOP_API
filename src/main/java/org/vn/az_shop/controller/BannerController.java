package org.vn.az_shop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.vn.az_shop.configuration.AccountDetailsImpl;
import org.vn.az_shop.dto.request.BannerFilterRequest;
import org.vn.az_shop.dto.request.CreateBannerRequest;
import org.vn.az_shop.dto.request.UpdateBannerRequest;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.dto.response.BannerResponse;
import org.vn.az_shop.service.IBannerService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/banners")
@Tag(name = "Banner Management", description = "API quản lý banner - Chỉ dành cho ADMIN")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('ADMIN')")
@CrossOrigin(origins = {"http://localhost:5173", "http://admin.azshop168.vn/",
        "http://azshop168.vn/", "https://admin.azshop168.vn/",
        "https://azshop168.vn/","http://46.250.228.124"}, allowCredentials = "true")
@Slf4j
public class BannerController {

    @Autowired
    private IBannerService bannerService;

    @PostMapping
    @Operation(summary = "Tạo banner mới", description = "Tạo banner mới - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<BannerResponse>> createBanner(@Valid @RequestBody CreateBannerRequest request) {
        try {
            Long userId = getCurrentUserId();
            BannerResponse banner = bannerService.createBanner(request, userId);
            return ResponseEntity.ok(ApiResponse.success(banner, "Tạo banner thành công"));
        } catch (Exception e) {
            log.error("Error creating banner", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{bannerId}")
    @Operation(summary = "Cập nhật banner", description = "Cập nhật thông tin banner - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<BannerResponse>> updateBanner(
            @PathVariable Long bannerId,
            @Valid @RequestBody UpdateBannerRequest request) {
        try {
            Long userId = getCurrentUserId();
            BannerResponse banner = bannerService.updateBanner(bannerId, request, userId);
            return ResponseEntity.ok(ApiResponse.success(banner, "Cập nhật banner thành công"));
        } catch (Exception e) {
            log.error("Error updating banner", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{bannerId}")
    @Operation(summary = "Xóa banner", description = "Xóa banner - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<Object>> deleteBanner(@PathVariable Long bannerId) {
        try {
            bannerService.deleteBanner(bannerId);
            return ResponseEntity.ok(ApiResponse.success("Xóa banner thành công"));
        } catch (Exception e) {
            log.error("Error deleting banner", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{bannerId}")
    @Operation(summary = "Lấy thông tin banner", description = "Lấy thông tin chi tiết banner - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<BannerResponse>> getBannerById(@PathVariable Long bannerId) {
        try {
            BannerResponse banner = bannerService.getBannerById(bannerId);
            return ResponseEntity.ok(ApiResponse.success(banner, "Lấy thông tin banner thành công"));
        } catch (Exception e) {
            log.error("Error getting banner", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    @Operation(summary = "Danh sách banner với bộ lọc", description = "Lấy danh sách banner với các bộ lọc - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<Page<BannerResponse>>> getBannersWithFilters(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) Integer position,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "sortOrder") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            BannerFilterRequest filterRequest = new BannerFilterRequest();
            filterRequest.setKeyword(keyword);
            filterRequest.setIsActive(isActive);
            filterRequest.setPosition(position);
            filterRequest.setSortBy(sortBy);
            filterRequest.setSortDirection(sortDirection);
            filterRequest.setPage(page);
            filterRequest.setSize(size);
            
            // Parse date strings if provided
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            if (startDate != null && !startDate.isEmpty()) {
                filterRequest.setStartDate(LocalDateTime.parse(startDate + " 00:00:00", formatter));
            }
            if (endDate != null && !endDate.isEmpty()) {
                filterRequest.setEndDate(LocalDateTime.parse(endDate + " 23:59:59", formatter));
            }
            
            Page<BannerResponse> banners = bannerService.getAllBanners(filterRequest);
            return ResponseEntity.ok(ApiResponse.success(banners, "Lấy danh sách banner thành công"));
        } catch (Exception e) {
            log.error("Error getting banners with filters", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{bannerId}/toggle-status")
    @Operation(summary = "Bật/tắt trạng thái banner", description = "Thay đổi trạng thái active của banner - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<BannerResponse>> toggleBannerStatus(@PathVariable Long bannerId) {
        try {
            Long userId = getCurrentUserId();
            BannerResponse banner = bannerService.toggleBannerStatus(bannerId, userId);
            return ResponseEntity.ok(ApiResponse.success(banner, "Thay đổi trạng thái banner thành công"));
        } catch (Exception e) {
            log.error("Error toggling banner status", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{bannerId}/sort-order")
    @Operation(summary = "Cập nhật thứ tự banner", description = "Cập nhật thứ tự sắp xếp banner - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<Object>> updateBannerSortOrder(
            @PathVariable Long bannerId,
            @RequestParam Integer sortOrder) {
        try {
            Long userId = getCurrentUserId();
            bannerService.updateBannerSortOrder(bannerId, sortOrder, userId);
            return ResponseEntity.ok(ApiResponse.success("Cập nhật thứ tự banner thành công"));
        } catch (Exception e) {
            log.error("Error updating banner sort order", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/statistics")
    @Operation(summary = "Thống kê banner", description = "Lấy thống kê về banner - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBannerStatistics() {
        try {
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalBanners", bannerService.getTotalBanners());
            statistics.put("activeBanners", bannerService.getActiveBannersCount());
            statistics.put("inactiveBanners", bannerService.getTotalBanners() - bannerService.getActiveBannersCount());

            // Statistics by position
            Map<String, Long> positionStats = new HashMap<>();
            positionStats.put("header", bannerService.getBannersByPositionCount(1));
            positionStats.put("sidebar", bannerService.getBannersByPositionCount(2));
            positionStats.put("footer", bannerService.getBannersByPositionCount(3));
            positionStats.put("homeSlider", bannerService.getBannersByPositionCount(4));
            statistics.put("positionStats", positionStats);

            return ResponseEntity.ok(ApiResponse.success(statistics, "Lấy thống kê banner thành công"));
        } catch (Exception e) {
            log.error("Error getting banner statistics", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/debug/sort-orders/{position}")
    @Operation(summary = "Debug sortOrder theo position", description = "Xem tất cả sortOrder trong position - DEBUG")
    public ResponseEntity<ApiResponse<Map<String, Object>>> debugSortOrders(@PathVariable Integer position) {
        try {
            Map<String, Object> debug = bannerService.debugSortOrdersByPosition(position);
            return ResponseEntity.ok(ApiResponse.success(debug, "Debug sortOrder thành công"));
        } catch (Exception e) {
            log.error("Error debugging sort orders", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || 
            !(authentication.getPrincipal() instanceof AccountDetailsImpl)) {
            throw new RuntimeException("Bạn cần đăng nhập để thực hiện chức năng này");
        }
        
        AccountDetailsImpl userDetails = (AccountDetailsImpl) authentication.getPrincipal();
        return userDetails.getAccount().getId();
    }
}
