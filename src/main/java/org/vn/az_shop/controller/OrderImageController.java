package org.vn.az_shop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.dto.response.FileUploadResponse;
import org.vn.az_shop.service.IMediaService;
import org.vn.az_shop.service.impl.FileUploadServiceImpl;

@RestController
@RequestMapping("/api")
@Tag(name = "Order Image Upload", description = "API upload hình ảnh đơn hàng")
@CrossOrigin(origins = {"http://localhost:5173", "http://admin.azshop168.vn/", 
        "http://azshop168.vn/", "http://46.250.228.124"}, allowCredentials = "true")
@Slf4j
public class OrderImageController {

    @Autowired
    private IMediaService mediaService;

    @Autowired
    private FileUploadServiceImpl fileUploadService;

    @PostMapping("/public/order")
    @Operation(summary = "Upload ảnh thanh toan", description = "Upload ảnh cho order ")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadCategoryImage(
            @RequestParam("file") MultipartFile file) {
        try {
            FileUploadResponse response = fileUploadService.uploadFile(file, "orders");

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
/*
    @PostMapping("/public/orders/upload-image")
    @Operation(summary = "Upload hình ảnh đơn hàng", 
               description = "Upload hình ảnh khi tạo đơn hàng (không cần đăng nhập)")
    public ResponseEntity<ApiResponse<String>> uploadOrderImage(
            @RequestParam("file") MultipartFile file) {
        try {
            log.info("Uploading order image: {}", file.getOriginalFilename());
            
            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("File không được để trống"));
            }
            
            // Check file size (max 5MB)
            if (file.getSize() > 5 * 1024 * 1024) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("File không được vượt quá 5MB"));
            }
            
            // Check file type
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Chỉ chấp nhận file hình ảnh"));
            }
            
            // Upload file với prefix "orders/"
            String imageUrl = mediaService.uploadFile(file, "orders");
            
            log.info("Order image uploaded successfully: {}", imageUrl);
            return ResponseEntity.ok(ApiResponse.success(imageUrl, "Upload hình ảnh thành công"));
            
        } catch (Exception e) {
            log.error("Error uploading order image", e);
            return ResponseEntity.badRequest().body(
                ApiResponse.error("Lỗi upload hình ảnh: " + e.getMessage()));
        }
    }*/

}
