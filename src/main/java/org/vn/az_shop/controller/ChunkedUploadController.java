package org.vn.az_shop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.dto.response.ChunkUploadResponse;
import org.vn.az_shop.service.IChunkedUploadService;
import org.vn.az_shop.utils.SecurityUtil;

import java.util.List;

@RestController
@RequestMapping("/api/admin/chunked-upload")
@Tag(name = "Chunked Upload", description = "API upload file lớn theo chunks - Chỉ dành cho ADMIN")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('ADMIN')")
@CrossOrigin(origins = {"http://localhost:5173", "https://localhost:5173", "https://admin.azshop168.vn/",
        "https://azshop168.vn/","http://46.250.228.124"}, allowCredentials = "true")
@Slf4j
public class ChunkedUploadController {

    @Autowired
    private IChunkedUploadService chunkedUploadService;

    @PostMapping("/initialize")
    @Operation(summary = "Khởi tạo upload", description = "Khởi tạo session upload cho file lớn")
    public ResponseEntity<ApiResponse<ChunkUploadResponse>> initializeUpload(
            @RequestParam String fileName,
            @RequestParam Long fileSize,
            @RequestParam String fileHash,
            @RequestParam Integer totalChunks,
            @RequestParam(defaultValue = "videos") String folder) {
        try {
            Long userId = SecurityUtil.getCurrentUserId();
            ChunkUploadResponse response = chunkedUploadService.initializeUpload(
                    fileName, fileSize, fileHash, totalChunks, folder, userId);
            
            return ResponseEntity.ok(ApiResponse.success(response, "Khởi tạo upload thành công"));
        } catch (Exception e) {
            log.error("Error initializing upload", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/chunk")
    @Operation(summary = "Upload chunk", description = "Upload một chunk của file")
    public ResponseEntity<ApiResponse<ChunkUploadResponse>> uploadChunk(
            @RequestParam String uploadId,
            @RequestParam Integer chunkIndex,
            @RequestParam("chunk") MultipartFile chunkFile) {
        try {
            ChunkUploadResponse response = chunkedUploadService.uploadChunk(uploadId, chunkIndex, chunkFile);
            return ResponseEntity.ok(ApiResponse.success(response, "Upload chunk thành công"));
        } catch (Exception e) {
            log.error("Error uploading chunk", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/complete")
    @Operation(summary = "Hoàn thành upload", description = "Hoàn thành upload và merge các chunks")
    public ResponseEntity<ApiResponse<ChunkUploadResponse>> completeUpload(@RequestParam String uploadId) {
        try {
            ChunkUploadResponse response = chunkedUploadService.completeUpload(uploadId);
            return ResponseEntity.ok(ApiResponse.success(response, "Hoàn thành upload thành công"));
        } catch (Exception e) {
            log.error("Error completing upload", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/cancel")
    @Operation(summary = "Hủy upload", description = "Hủy upload và xóa các chunks")
    public ResponseEntity<ApiResponse<Void>> cancelUpload(@RequestParam String uploadId) {
        try {
            chunkedUploadService.cancelUpload(uploadId);
            return ResponseEntity.ok(ApiResponse.success(null, "Hủy upload thành công"));
        } catch (Exception e) {
            log.error("Error cancelling upload", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/status")
    @Operation(summary = "Trạng thái upload", description = "Lấy trạng thái upload hiện tại")
    public ResponseEntity<ApiResponse<ChunkUploadResponse>> getUploadStatus(@RequestParam String uploadId) {
        try {
            ChunkUploadResponse response = chunkedUploadService.getUploadStatus(uploadId);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy trạng thái thành công"));
        } catch (Exception e) {
            log.error("Error getting upload status", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/my-uploads")
    @Operation(summary = "Upload của tôi", description = "Lấy danh sách upload của user hiện tại")
    public ResponseEntity<ApiResponse<List<ChunkUploadResponse>>> getUserUploads() {
        try {
            Long userId = SecurityUtil.getCurrentUserId();
            List<ChunkUploadResponse> response = chunkedUploadService.getUserUploads(userId);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách upload thành công"));
        } catch (Exception e) {
            log.error("Error getting user uploads", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/check-duplicate")
    @Operation(summary = "Kiểm tra file trùng", description = "Kiểm tra file đã tồn tại dựa trên hash")
    public ResponseEntity<ApiResponse<ChunkUploadResponse>> checkFileExists(@RequestParam String fileHash) {
        try {
            ChunkUploadResponse response = chunkedUploadService.checkFileExists(fileHash);
            return ResponseEntity.ok(ApiResponse.success(response, "Kiểm tra file thành công"));
        } catch (Exception e) {
            log.error("Error checking file exists", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/cleanup")
    @Operation(summary = "Dọn dẹp sessions hết hạn", description = "Dọn dẹp các upload sessions đã hết hạn")
    public ResponseEntity<ApiResponse<Void>> cleanupExpiredSessions() {
        try {
            chunkedUploadService.cleanupExpiredSessions();
            return ResponseEntity.ok(ApiResponse.success(null, "Dọn dẹp thành công"));
        } catch (Exception e) {
            log.error("Error cleaning up sessions", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
