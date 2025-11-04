package org.vn.az_shop.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vn.az_shop.dto.request.CreatePolicyRequest;
import org.vn.az_shop.dto.request.UpdatePolicyRequest;
import org.vn.az_shop.dto.response.PolicyResponse;
import org.vn.az_shop.model.Policy;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface IPolicyService {

    /**
     * Tạo chính sách mới
     */
    PolicyResponse createPolicy(CreatePolicyRequest request, Long userId);

    /**
     * Cập nhật chính sách
     */
    PolicyResponse updatePolicy(Long policyId, UpdatePolicyRequest request, Long userId);

    /**
     * Lấy chính sách theo ID
     */
    PolicyResponse getPolicyById(Long policyId);

    /**
     * Xóa chính sách
     */
    void deletePolicy(Long policyId);

    /**
     * Lấy tất cả chính sách với phân trang
     */
    Page<PolicyResponse> getAllPolicies(Pageable pageable);

    /**
     * Tìm kiếm chính sách theo tiêu đề
     */
    Page<PolicyResponse> searchPoliciesByTitle(String title, Pageable pageable);

    /**
     * Lấy chính sách sắp hết hiệu lực
     */
    List<PolicyResponse> getPoliciesExpiringBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Top chính sách được xem nhiều nhất
     */
    List<PolicyResponse> getTopViewedPolicies(int limit);

    /**
     * Báo cáo tổng quan chính sách
     */
    Map<String, Object> getPolicySummary();

    /**
     * Lấy chính sách theo người tạo
     */
    Page<PolicyResponse> getPoliciesByCreator(Long createdById, Pageable pageable);
}

