package org.vn.az_shop.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.repository.IOrderItemRepository;
import org.vn.az_shop.repository.IProductAttributeRepository;
import org.vn.az_shop.repository.IProductRepository;
import org.vn.az_shop.repository.IProductSpecificationRepository;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@Slf4j
public class DebugController {

    @Autowired
    private IProductRepository productRepository;
    
    @Autowired
    private IProductSpecificationRepository productSpecificationRepository;
    
    @Autowired
    private IProductAttributeRepository productAttributeRepository;
    
    @Autowired
    private IOrderItemRepository orderItemRepository;

    @GetMapping("/product/{productId}/constraints")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkProductConstraints(@PathVariable Long productId) {
        try {
            log.info("Checking constraints for product ID: {}", productId);
            
            Map<String, Object> result = new HashMap<>();
            
            // Check if product exists
            boolean exists = productRepository.existsById(productId);
            result.put("productExists", exists);
            
            if (exists) {
                // Count related data
                long specCount = productSpecificationRepository.countByProductId(productId);
                long attrCount = productAttributeRepository.countByProductId(productId);
                long orderItemCount = orderItemRepository.countByProductId(productId);
                
                result.put("specificationsCount", specCount);
                result.put("attributesCount", attrCount);
                result.put("orderItemsCount", orderItemCount);
                result.put("canDelete", orderItemCount == 0);
                result.put("deleteBlockReason", orderItemCount > 0 ? "Product is in " + orderItemCount + " orders" : null);
            }
            
            return ResponseEntity.ok(ApiResponse.success(result, "Kiểm tra constraint thành công"));
            
        } catch (Exception e) {
            log.error("Error checking product constraints", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/product/{productId}/force-delete")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> forceDeleteProduct(@PathVariable Long productId) {
        try {
            log.info("=== FORCE DELETE PRODUCT ID: {} ===", productId);
            
            Map<String, Object> result = new HashMap<>();
            
            // Check if product exists
            boolean exists = productRepository.existsById(productId);
            if (!exists) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Sản phẩm không tồn tại"));
            }
            
            // Step 1: Delete specifications
            log.info("Deleting specifications...");
            int specDeleted = productSpecificationRepository.deleteByProductId(productId);
            result.put("specificationsDeleted", specDeleted);
            
            // Step 2: Delete attributes
            log.info("Deleting attributes...");
            int attrDeleted = productAttributeRepository.deleteByProductId(productId);
            result.put("attributesDeleted", attrDeleted);
            
            // Step 3: Delete product
            log.info("Deleting product...");
            productRepository.deleteById(productId);
            productRepository.flush();
            
            // Verify deletion
            boolean stillExists = productRepository.existsById(productId);
            result.put("productDeleted", !stillExists);
            result.put("verificationPassed", !stillExists);
            
            if (stillExists) {
                log.error("CRITICAL: Product still exists after delete!");
                return ResponseEntity.badRequest().body(ApiResponse.error("Sản phẩm vẫn tồn tại sau khi xóa"));
            }
            
            log.info("=== FORCE DELETE SUCCESSFUL ===");
            return ResponseEntity.ok(ApiResponse.success(result, "Xóa sản phẩm thành công"));
            
        } catch (Exception e) {
            log.error("Error force deleting product", e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Lỗi xóa sản phẩm: " + e.getMessage()));
        }
    }
}
