package org.vn.az_shop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.vn.az_shop.dto.request.BannerFilterRequest;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.dto.response.BannerResponse;
import org.vn.az_shop.service.IBannerService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/public/banners")
@Tag(name = "Public Banner API", description = "API công khai cho banner")
@Slf4j
public class PublicBannerController {

    @Autowired
    private IBannerService bannerService;

    @GetMapping
    @Operation(summary = "Danh sách banner với bộ lọc")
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



    @GetMapping("/{id}")
    @Operation(summary = "Lấy banner theo ID", description = "Lấy thông tin chi tiết banner (dành cho khách hàng)")
    public ResponseEntity<ApiResponse<BannerResponse>> getBannerById(@PathVariable Long id) {
        try {
            BannerResponse response = bannerService.getBannerById(id);
            
            // Chỉ cho phép xem banner đang active
            if (!response.getIsActive()) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Banner không khả dụng"));
            }
            
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thông tin banner thành công"));
        } catch (Exception e) {
            log.error("Error getting banner", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

}
