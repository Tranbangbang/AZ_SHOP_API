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
import org.vn.az_shop.dto.response.FileUploadResponse;
import org.vn.az_shop.service.IFileUploadService;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/admin/upload")
@Tag(name = "File Upload", description = "API upload file - Chỉ dành cho ADMIN")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('ADMIN')")
@CrossOrigin(origins = {"http://localhost:5173", "https://localhost:5173", "http://46.250.228.124"}, allowCredentials = "true")
@Slf4j
public class FileUploadController {

    @Autowired
    private IFileUploadService fileUploadService;

    @PostMapping("/single")
    @Operation(summary = "Upload một file", description = "Upload một file ảnh")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadSingleFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folder", defaultValue = "general") String folder) {
        try {
            FileUploadResponse response = fileUploadService.uploadFile(file, folder);
            
            if (response.getSuccess()) {
                return ResponseEntity.ok(ApiResponse.success(response, "Upload file thành công"));
            } else {
                return ResponseEntity.badRequest().body(ApiResponse.error(response.getMessage()));
            }
        } catch (Exception e) {
            log.error("Error uploading single file", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/multiple")
    @Operation(summary = "Upload nhiều file", description = "Upload nhiều file ảnh cùng lúc ")
    public ResponseEntity<ApiResponse<List<FileUploadResponse>>> uploadMultipleFiles(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(value = "folder", defaultValue = "general") String folder) {
        try {
            List<FileUploadResponse> responses = fileUploadService.uploadFiles(files, folder);
            
            // Check if any upload was successful
            boolean hasSuccess = responses.stream().anyMatch(FileUploadResponse::getSuccess);
            
            if (hasSuccess) {
                return ResponseEntity.ok(ApiResponse.success(responses, "Upload files hoàn tất"));
            } else {
                return ResponseEntity.badRequest().body(ApiResponse.error("Tất cả files upload thất bại"));
            }
        } catch (Exception e) {
            log.error("Error uploading multiple files", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/banner")
    @Operation(summary = "Upload ảnh banner", description = "Upload ảnh cho banner () - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadBannerImage(
            @RequestParam("file") MultipartFile file) {
        try {
            FileUploadResponse response = fileUploadService.uploadFileWithProcessing(file, "banners", true);
            
            if (response.getSuccess()) {
                return ResponseEntity.ok(ApiResponse.success(response, "Upload ảnh banner thành công"));
            } else {
                return ResponseEntity.badRequest().body(ApiResponse.error(response.getMessage()));
            }
        } catch (Exception e) {
            log.error("Error uploading banner image", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/product")
    @Operation(summary = "Upload ảnh sản phẩm", description = "Upload ảnh cho sản phẩm  - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadProductImage(
            @RequestParam("file") MultipartFile file) {
        try {
            FileUploadResponse response = fileUploadService.uploadFileWithProcessing(file, "products", true);
            
            if (response.getSuccess()) {
                return ResponseEntity.ok(ApiResponse.success(response, "Upload ảnh sản phẩm thành công"));
            } else {
                return ResponseEntity.badRequest().body(ApiResponse.error(response.getMessage()));
            }
        } catch (Exception e) {
            log.error("Error uploading product image", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/category")
    @Operation(summary = "Upload ảnh danh mục", description = "Upload ảnh cho danh mục ")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadCategoryImage(
            @RequestParam("file") MultipartFile file) {
        try {
            FileUploadResponse response = fileUploadService.uploadFile(file, "categories");
            
            if (response.getSuccess()) {
                return ResponseEntity.ok(ApiResponse.success(response, "Upload ảnh danh mục thành công"));
            } else {
                return ResponseEntity.badRequest().body(ApiResponse.error(response.getMessage()));
            }
        } catch (Exception e) {
            log.error("Error uploading category image", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{folder}/{fileName}")
    @Operation(summary = "Xóa file", description = "Xóa file đã upload ")
    public ResponseEntity<ApiResponse<Object>> deleteFile(
            @PathVariable String folder,
            @PathVariable String fileName) {
        try {
            boolean deleted = fileUploadService.deleteFile(fileName, folder);
            
            if (deleted) {
                return ResponseEntity.ok(ApiResponse.success("Xóa file thành công"));
            } else {
                return ResponseEntity.badRequest().body(ApiResponse.error("Không tìm thấy file hoặc xóa thất bại"));
            }
        } catch (Exception e) {
            log.error("Error deleting file", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/check/{folder}/{fileName}")
    @Operation(summary = "Kiểm tra file tồn tại", description = "Kiểm tra file có tồn tại không ")
    public ResponseEntity<ApiResponse<Boolean>> checkFileExists(
            @PathVariable String folder,
            @PathVariable String fileName) {
        try {
            boolean exists = fileUploadService.fileExists(fileName, folder);
            return ResponseEntity.ok(ApiResponse.success(exists, exists ? "File tồn tại" : "File không tồn tại"));
        } catch (Exception e) {
            log.error("Error checking file existence", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/video")
    @Operation(summary = "Upload video", description = "Upload video cho sản phẩm - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadVideo(
            @RequestParam("file") MultipartFile file) {
        try {
            FileUploadResponse response = fileUploadService.uploadFile(file, "videos");

            if (response.getSuccess()) {
                return ResponseEntity.ok(ApiResponse.success(response, "Upload video thành công"));
            } else {
                return ResponseEntity.badRequest().body(ApiResponse.error(response.getMessage()));
            }
        } catch (Exception e) {
            log.error("Error uploading video", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }



    @PostMapping("/videos")
    @Operation(summary = "Upload nhiều video", description = "Upload nhiều video cùng lúc - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<List<FileUploadResponse>>> uploadMultipleVideos(
            @RequestParam("files") MultipartFile[] files) {
        try {
            List<FileUploadResponse> responses = new ArrayList<>();

            for (MultipartFile file : files) {
                FileUploadResponse response = fileUploadService.uploadFile(file, "videos");
                responses.add(response);
            }

            return ResponseEntity.ok(ApiResponse.success(responses, "Upload video thành công"));
        } catch (Exception e) {
            log.error("Error uploading multiple videos", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }


}
