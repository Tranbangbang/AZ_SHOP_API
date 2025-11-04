package org.vn.az_shop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.vn.az_shop.dto.request.CreatePolicyRequest;
import org.vn.az_shop.dto.request.UpdatePolicyRequest;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.dto.response.PolicyResponse;
import org.vn.az_shop.model.Policy;
import org.vn.az_shop.service.IPolicyService;
import org.vn.az_shop.utils.SecurityUtil;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/policies")
@Tag(name = "Policy Management", description = "API quản lý chính sách - Chỉ dành cho ADMIN")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('ADMIN')")
@CrossOrigin(origins = {"http://localhost:5173", "https://localhost:5173", "http://46.250.228.124"}, allowCredentials = "true")
@Slf4j
public class PolicyController {

    @Autowired
    private IPolicyService policyService;

    @PostMapping
    @Operation(summary = "Tạo chính sách mới", description = "Tạo chính sách mới trong hệ thống")
    public ResponseEntity<ApiResponse<PolicyResponse>> createPolicy(@Valid @RequestBody CreatePolicyRequest request) {
        try {
            Long userId = SecurityUtil.getCurrentUserId();
            PolicyResponse response = policyService.createPolicy(request, userId);
            return ResponseEntity.ok(ApiResponse.success(response, "Tạo chính sách thành công"));
        } catch (Exception e) {
            log.error("Error creating policy", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật chính sách", description = "Cập nhật thông tin chính sách")
    public ResponseEntity<ApiResponse<PolicyResponse>> updatePolicy(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePolicyRequest request) {
        try {
            Long userId = SecurityUtil.getCurrentUserId();
            PolicyResponse response = policyService.updatePolicy(id, request, userId);
            return ResponseEntity.ok(ApiResponse.success(response, "Cập nhật chính sách thành công"));
        } catch (Exception e) {
            log.error("Error updating policy", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }


    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa chính sách", description = "Xóa chính sách khỏi hệ thống")
    public ResponseEntity<ApiResponse<Void>> deletePolicy(@PathVariable Long id) {
        try {
            policyService.deletePolicy(id);
            return ResponseEntity.ok(ApiResponse.success(null, "Xóa chính sách thành công"));
        } catch (Exception e) {
            log.error("Error deleting policy", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    @Operation(summary = "Danh sách chính sách", description = "Lấy danh sách chính sách với phân trang")
    public ResponseEntity<ApiResponse<Page<PolicyResponse>>> getPolicies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String policyType,
            @RequestParam(required = false) String title) {
        try {
            Sort sort = Sort.by(sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);

            // Sử dụng phương thức đơn giản
            Page<PolicyResponse> response = policyService.getAllPolicies(pageable);

            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách chính sách thành công"));
        } catch (Exception e) {
            log.error("Error getting policies", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }



   /* @GetMapping("/history/{policyType}")
    @Operation(summary = "Lịch sử phiên bản", description = "Lấy lịch sử các phiên bản của một loại chính sách")
    public ResponseEntity<ApiResponse<List<PolicyResponse>>> getPolicyVersionHistory(@PathVariable Policy.PolicyType policyType) {
        try {
            List<PolicyResponse> response = policyService.getPolicyVersionHistory(policyType);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy lịch sử phiên bản thành công"));
        } catch (Exception e) {
            log.error("Error getting policy version history", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }*/


   /* @GetMapping("/search")
    @Operation(summary = "Tìm kiếm theo tags", description = "Tìm kiếm chính sách theo tags")
    public ResponseEntity<ApiResponse<Page<PolicyResponse>>> searchPoliciesByTag(
            @RequestParam String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<PolicyResponse> response = policyService.searchPoliciesByTag(tag, pageable);
            return ResponseEntity.ok(ApiResponse.success(response, "Tìm kiếm chính sách thành công"));
        } catch (Exception e) {
            log.error("Error searching policies by tag", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }*/


    /*@GetMapping("/expiring")
    @Operation(summary = "Chính sách sắp hết hiệu lực", description = "Lấy danh sách chính sách sắp hết hiệu lực")
    public ResponseEntity<ApiResponse<List<PolicyResponse>>> getPoliciesExpiringBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            List<PolicyResponse> response = policyService.getPoliciesExpiringBetween(startDate, endDate);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy chính sách sắp hết hiệu lực thành công"));
        } catch (Exception e) {
            log.error("Error getting expiring policies", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
*/
   /* @GetMapping("/top-viewed")
    @Operation(summary = "Top chính sách được xem nhiều", description = "Lấy danh sách chính sách được xem nhiều nhất")
    public ResponseEntity<ApiResponse<List<PolicyResponse>>> getTopViewedPolicies(
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<PolicyResponse> response = policyService.getTopViewedPolicies(limit);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy top chính sách thành công"));
        } catch (Exception e) {
            log.error("Error getting top viewed policies", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }*/

    @GetMapping("/summary")
    @Operation(summary = "Báo cáo tổng quan chính sách", description = "Lấy báo cáo tổng quan về chính sách")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPolicySummary() {
        try {
            Map<String, Object> response = policyService.getPolicySummary();
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy báo cáo tổng quan thành công"));
        } catch (Exception e) {
            log.error("Error getting policy summary", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

   /* @GetMapping("/by-creator/{createdById}")
    @Operation(summary = "Chính sách theo người tạo", description = "Lấy danh sách chính sách theo người tạo")
    public ResponseEntity<ApiResponse<Page<PolicyResponse>>> getPoliciesByCreator(
            @PathVariable Long createdById,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<PolicyResponse> response = policyService.getPoliciesByCreator(createdById, pageable);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy chính sách theo người tạo thành công"));
        } catch (Exception e) {
            log.error("Error getting policies by creator", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }*/


}
