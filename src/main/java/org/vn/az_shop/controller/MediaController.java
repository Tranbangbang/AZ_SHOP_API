package org.vn.az_shop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.service.IMediaService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/media")
@Tag(name = "Media Management", description = "API quản lý media - Chỉ dành cho ADMIN")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('ADMIN')")
@CrossOrigin(origins = {"http://localhost:5173", "https://localhost:5173", "http://46.250.228.124"}, allowCredentials = "true")
@Slf4j
public class MediaController {

    @Autowired
    private IMediaService mediaService;

    @GetMapping("/images")
    @Operation(summary = "Lấy danh sách tất cả ảnh", description = "Lấy danh sách tất cả ảnh trong hệ thống")
    public ResponseEntity<ApiResponse<Map<String, List<String>>>> getAllImages() {
        try {
            Map<String, List<String>> images = mediaService.getAllImages();
            return ResponseEntity.ok(ApiResponse.success(images, "Lấy danh sách ảnh thành công"));
        } catch (Exception e) {
            log.error("Error getting all images", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/videos")
    @Operation(summary = "Lấy danh sách tất cả video", description = "Lấy danh sách tất cả video trong hệ thống")
    public ResponseEntity<ApiResponse<Map<String, List<String>>>> getAllVideos() {
        try {
            Map<String, List<String>> videos = mediaService.getAllVideos();
            return ResponseEntity.ok(ApiResponse.success(videos, "Lấy danh sách video thành công"));
        } catch (Exception e) {
            log.error("Error getting all videos", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/banners")
    @Operation(summary = "Lấy danh sách tất cả banner", description = "Lấy danh sách tất cả banner trong hệ thống")
    public ResponseEntity<ApiResponse<List<String>>> getAllBanners() {
        try {
            List<String> banners = mediaService.getAllBannerImages();
            return ResponseEntity.ok(ApiResponse.success(banners, "Lấy danh sách banner thành công"));
        } catch (Exception e) {
            log.error("Error getting all banners", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/summary")
    @Operation(summary = "Tổng quan media", description = "Lấy thống kê tổng quan về media trong hệ thống")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMediaSummary() {
        try {
            Map<String, Object> summary = mediaService.getMediaSummary();
            return ResponseEntity.ok(ApiResponse.success(summary, "Lấy tổng quan media thành công"));
        } catch (Exception e) {
            log.error("Error getting media summary", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/cleanup")
    @Operation(summary = "Dọn dẹp file không sử dụng", description = "Xóa các file media không được sử dụng trong hệ thống")
    public ResponseEntity<ApiResponse<Map<String, Object>>> cleanupUnusedMedia() {
        try {
            Map<String, Object> result = mediaService.cleanupUnusedMedia();
            return ResponseEntity.ok(ApiResponse.success(result, "Dọn dẹp media thành công"));
        } catch (Exception e) {
            log.error("Error cleaning up media", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
