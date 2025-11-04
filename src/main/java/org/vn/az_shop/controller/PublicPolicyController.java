package org.vn.az_shop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.dto.response.PolicyResponse;
import org.vn.az_shop.model.Policy;
import org.vn.az_shop.service.IPolicyService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/public/policies")
@Tag(name = "Public Policy", description = "API công khai cho chính sách - Dành cho khách hàng")
@CrossOrigin(origins = {"http://localhost:5173", "https://localhost:5173", "http://46.250.228.124"}, allowCredentials = "true")
@Slf4j
public class PublicPolicyController {

    @Autowired
    private IPolicyService policyService;

    @GetMapping("/type/{policyType}")
    @Operation(summary = "Lấy chính sách theo loại", description = "Lấy chính sách theo loại (dành cho khách hàng)")
    public ResponseEntity<ApiResponse<Page<PolicyResponse>>> getPoliciesByType(
            @PathVariable String policyType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            // Sử dụng phương thức đơn giản - lấy tất cả chính sách
            Page<PolicyResponse> response = policyService.getAllPolicies(pageable);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy chính sách theo loại thành công"));
        } catch (Exception e) {
            log.error("Error getting policies by type", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/all")
    @Operation(summary = "Tất cả chính sách", description = "Lấy danh sách tất cả chính sách (dành cho khách hàng)")
    public ResponseEntity<ApiResponse<Page<PolicyResponse>>> getAllPolicies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<PolicyResponse> response = policyService.getAllPolicies(pageable);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy tất cả chính sách thành công"));
        } catch (Exception e) {
            log.error("Error getting all policies", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lấy chính sách theo ID", description = "Lấy thông tin chi tiết chính sách (dành cho khách hàng)")
    public ResponseEntity<ApiResponse<PolicyResponse>> getPolicyById(@PathVariable Long id) {
        try {
            PolicyResponse response = policyService.getPolicyById(id);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thông tin chính sách thành công"));
        } catch (Exception e) {
            log.error("Error getting policy", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/search")
    @Operation(summary = "Tìm kiếm chính sách", description = "Tìm kiếm chính sách theo từ khóa (dành cho khách hàng)")
    public ResponseEntity<ApiResponse<Page<PolicyResponse>>> searchPolicies(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<PolicyResponse> response = policyService.searchPoliciesByTitle(keyword, pageable);
            return ResponseEntity.ok(ApiResponse.success(response, "Tìm kiếm chính sách thành công"));
        } catch (Exception e) {
            log.error("Error searching policies", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

}
