package org.vn.az_shop.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.vn.az_shop.dto.request.CreatePolicyRequest;
import org.vn.az_shop.dto.request.UpdatePolicyRequest;
import org.vn.az_shop.dto.response.PolicyResponse;
import org.vn.az_shop.exception.ResourceNotFoundException;
import org.vn.az_shop.model.Account;
import org.vn.az_shop.model.Policy;
import org.vn.az_shop.repository.IAccountRepository;
import org.vn.az_shop.repository.IPolicyRepository;
import org.vn.az_shop.service.IPolicyService;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class PolicyServiceImpl implements IPolicyService {

    @Autowired
    private IPolicyRepository policyRepository;

    @Autowired
    private IAccountRepository accountRepository;

    @Override
    public PolicyResponse createPolicy(CreatePolicyRequest request, Long userId) {
        try {
            log.info("Creating policy: {}", request.getTitle());

            // Create policy
            Policy policy = Policy.builder()
                    .policyType(request.getPolicyType())
                    .title(request.getTitle())
                    .content(request.getContent())
                    .build();

            Policy savedPolicy = policyRepository.save(policy);
            log.info("Policy created successfully with ID: {}", savedPolicy.getId());

            return convertToPolicyResponse(savedPolicy);

        } catch (Exception e) {
            log.error("Error creating policy", e);
            throw new RuntimeException("Đã xảy ra lỗi khi tạo chính sách: " + e.getMessage());
        }
    }

    @Override
    public PolicyResponse updatePolicy(Long policyId, UpdatePolicyRequest request, Long userId) {
        try {
            log.info("Updating policy with ID: {}", policyId);

            // Validate policy exists
            Policy policy = policyRepository.findById(policyId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chính sách"));

            // Update policy fields
            policy.setPolicyType(request.getPolicyType());
            policy.setTitle(request.getTitle());
            policy.setContent(request.getContent());

            Policy updatedPolicy = policyRepository.save(policy);
            log.info("Policy updated successfully with ID: {}", updatedPolicy.getId());

            return convertToPolicyResponse(updatedPolicy);

        } catch (Exception e) {
            log.error("Error updating policy", e);
            throw new RuntimeException("Đã xảy ra lỗi khi cập nhật chính sách: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PolicyResponse getPolicyById(Long policyId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chính sách"));
        return convertToPolicyResponse(policy);
    }

    @Override
    public void deletePolicy(Long policyId) {
        try {
            log.info("Deleting policy with ID: {}", policyId);

            // Validate policy exists
            if (!policyRepository.existsById(policyId)) {
                throw new ResourceNotFoundException("Không tìm thấy chính sách");
            }

            policyRepository.deleteById(policyId);
            log.info("Policy deleted successfully with ID: {}", policyId);

        } catch (Exception e) {
            log.error("Error deleting policy", e);
            throw new RuntimeException("Đã xảy ra lỗi khi xóa chính sách: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PolicyResponse> getAllPolicies(Pageable pageable) {
        Page<Policy> policies = policyRepository.findAll(pageable);
        return policies.map(this::convertToPolicyResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PolicyResponse> searchPoliciesByTitle(String title, Pageable pageable) {
        try {
            log.info("Searching policies by title: {}", title);
            Page<Policy> policies = policyRepository.findByTitleContainingIgnoreCase(title, pageable);
            return policies.map(this::convertToPolicyResponse);
        } catch (Exception e) {
            log.error("Error searching policies by title", e);
            throw new RuntimeException("Đã xảy ra lỗi khi tìm kiếm chính sách: " + e.getMessage());
        }
    }

    @Override
    public List<PolicyResponse> getPoliciesExpiringBetween(LocalDateTime startDate, LocalDateTime endDate) {
        return List.of();
    }

    @Override
    public List<PolicyResponse> getTopViewedPolicies(int limit) {
        return List.of();
    }

    @Override
    public Map<String, Object> getPolicySummary() {
        return Map.of();
    }

    @Override
    public Page<PolicyResponse> getPoliciesByCreator(Long createdById, Pageable pageable) {
        return null;
    }


    private PolicyResponse convertToPolicyResponse(Policy policy) {
        return PolicyResponse.builder()
                .id(policy.getId())
                .policyType(policy.getPolicyType())
                .title(policy.getTitle())
                .content(policy.getContent())
                .createdAt(policy.getCreatedAt())
                .updatedAt(policy.getUpdatedAt())
                .build();
    }
}
