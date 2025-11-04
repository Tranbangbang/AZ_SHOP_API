package org.vn.az_shop.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.vn.az_shop.dto.request.CreateBrandRequest;
import org.vn.az_shop.dto.response.BrandResponse;
import org.vn.az_shop.exception.ResourceNotFoundException;
import org.vn.az_shop.model.Account;
import org.vn.az_shop.model.Brand;
import org.vn.az_shop.repository.IAccountRepository;
import org.vn.az_shop.repository.IBrandRepository;
import org.vn.az_shop.service.IBrandService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class BrandServiceImpl implements IBrandService {

    @Autowired
    private IBrandRepository brandRepository;

    @Autowired
    private IAccountRepository accountRepository;

    @Override
    public BrandResponse createBrand(CreateBrandRequest request, Long userId) {
        try {
            log.info("Creating brand: {}", request.getName());

            Account user = accountRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

            // Check name exists
            if (brandRepository.existsByName(request.getName())) {
                throw new RuntimeException("Tên thương hiệu đã tồn tại: " + request.getName());
            }

            // Generate slug
            String slug = generateSlug(request.getName());
            if (brandRepository.existsBySlug(slug)) {
                slug = slug + "-" + System.currentTimeMillis();
            }

            // Auto-assign sortOrder if not provided
            Integer sortOrder = request.getSortOrder();
            if (sortOrder == null || sortOrder <= 0) {
                sortOrder = brandRepository.findMaxSortOrder() + 1;
            }

            Brand brand = Brand.builder()
                    .name(request.getName())
                    .slug(slug)
                    .description(request.getDescription())
                    .logoUrl(request.getLogoUrl())
                    .websiteUrl(request.getWebsiteUrl())
                    .sortOrder(sortOrder)
                    .isActive(request.getIsActive())

                    .build();

            Brand savedBrand = brandRepository.save(brand);
            log.info("Brand created successfully with ID: {}", savedBrand.getId());

            return convertToBrandResponse(savedBrand);

        } catch (Exception e) {
            log.error("Error creating brand", e);
            throw new RuntimeException("Đã xảy ra lỗi khi tạo thương hiệu: " + e.getMessage());
        }
    }

    @Override
    public BrandResponse updateBrand(Long brandId, CreateBrandRequest request, Long userId) {
        try {
            log.info("Updating brand with ID: {}", brandId);

            Brand brand = brandRepository.findById(brandId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu"));

            Account user = accountRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

            // Check name exists (exclude current brand)
            if (!request.getName().equals(brand.getName()) && brandRepository.existsByName(request.getName())) {
                throw new RuntimeException("Tên thương hiệu đã tồn tại: " + request.getName());
            }

            // Update fields
            brand.setName(request.getName());
            brand.setDescription(request.getDescription());
            brand.setLogoUrl(request.getLogoUrl());
            brand.setWebsiteUrl(request.getWebsiteUrl());
            brand.setIsActive(request.getIsActive());

            if (request.getSortOrder() != null) {
                brand.setSortOrder(request.getSortOrder());
            }

            // Update slug if name changed
            String newSlug = generateSlug(request.getName());
            if (!newSlug.equals(brand.getSlug())) {
                if (brandRepository.existsBySlug(newSlug)) {
                    newSlug = newSlug + "-" + System.currentTimeMillis();
                }
                brand.setSlug(newSlug);
            }

            Brand updatedBrand = brandRepository.save(brand);
            log.info("Brand updated successfully with ID: {}", updatedBrand.getId());

            return convertToBrandResponse(updatedBrand);

        } catch (ResourceNotFoundException e) {
            log.error("Brand not found", e);
            throw e;
        } catch (Exception e) {
            log.error("Error updating brand", e);
            throw new RuntimeException("Đã xảy ra lỗi khi cập nhật thương hiệu: " + e.getMessage());
        }
    }

    @Override
    public void deleteBrand(Long brandId) {
        try {
            log.info("Deleting brand with ID: {}", brandId);

            Brand brand = brandRepository.findById(brandId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu"));

            // Check if brand has products
            long productCount = brandRepository.countProductsByBrand(brandId);
            if (productCount > 0) {
                throw new RuntimeException("Không thể xóa thương hiệu đang có sản phẩm");
            }

            brandRepository.delete(brand);
            log.info("Brand deleted successfully with ID: {}", brandId);

        } catch (ResourceNotFoundException e) {
            log.error("Brand not found", e);
            throw e;
        } catch (Exception e) {
            log.error("Error deleting brand", e);
            throw new RuntimeException("Đã xảy ra lỗi khi xóa thương hiệu: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public BrandResponse getBrandById(Long brandId) {
        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu"));
        return convertToBrandResponse(brand);
    }

    @Override
    @Transactional(readOnly = true)
    public BrandResponse getBrandBySlug(String slug) {
        Brand brand = brandRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu"));
        return convertToBrandResponse(brand);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BrandResponse> getAllBrands() {
        List<Brand> brands = brandRepository.findAll();
        return brands.stream()
                .map(this::convertToBrandResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BrandResponse> getActiveBrands() {
        List<Brand> brands = brandRepository.findByIsActiveOrderBySortOrderAsc(true);
        return brands.stream()
                .map(this::convertToBrandResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BrandResponse> getBrandsWithFilters(String keyword, Boolean isActive, Pageable pageable) {
        Page<Brand> brands = brandRepository.findWithFilters(keyword, isActive, pageable);
        return brands.map(this::convertToBrandResponse);
    }

    @Override
    public BrandResponse toggleBrandStatus(Long brandId, Long userId) {
        try {
            Brand brand = brandRepository.findById(brandId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu"));

            Account user = accountRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

            brand.setIsActive(!brand.getIsActive());

            Brand updatedBrand = brandRepository.save(brand);
            log.info("Brand status toggled: ID={}, newStatus={}", brandId, updatedBrand.getIsActive());

            return convertToBrandResponse(updatedBrand);

        } catch (Exception e) {
            log.error("Error toggling brand status", e);
            throw new RuntimeException("Đã xảy ra lỗi khi thay đổi trạng thái thương hiệu: " + e.getMessage());
        }
    }

    @Override
    public void updateBrandSortOrder(Long brandId, Integer newSortOrder, Long userId) {
        try {
            Brand brand = brandRepository.findById(brandId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu"));

            Account user = accountRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

            brand.setSortOrder(newSortOrder);

            brandRepository.save(brand);
            log.info("Brand sort order updated: ID={}, newSortOrder={}", brandId, newSortOrder);

        } catch (Exception e) {
            log.error("Error updating brand sort order", e);
            throw new RuntimeException("Đã xảy ra lỗi khi cập nhật thứ tự thương hiệu: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public long getTotalBrands() {
        return brandRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long getActiveBrandsCount() {
        return brandRepository.findByIsActiveOrderBySortOrderAsc(true).size();
    }

    // Helper methods
    private BrandResponse convertToBrandResponse(Brand brand) {
        BrandResponse.BrandResponseBuilder builder = BrandResponse.builder()
                .id(brand.getId())
                .name(brand.getName())
                .slug(brand.getSlug())
                .description(brand.getDescription())
                .logoUrl(brand.getLogoUrl())
                .websiteUrl(brand.getWebsiteUrl())
                .sortOrder(brand.getSortOrder())
                .isActive(brand.getIsActive())
                .createdAt(brand.getCreatedAt())
                .updatedAt(brand.getUpdatedAt());

        // Add creator info


        // Add product count
        try {
            long productCount = brandRepository.countProductsByBrand(brand.getId());
            builder.productCount(productCount);
        } catch (Exception e) {
            builder.productCount(0L);
        }

        return builder.build();
    }

    private String generateSlug(String name) {
        if (!StringUtils.hasText(name)) {
            return "";
        }

        return name.toLowerCase()
                .replaceAll("[àáạảãâầấậẩẫăằắặẳẵ]", "a")
                .replaceAll("[èéẹẻẽêềếệểễ]", "e")
                .replaceAll("[ìíịỉĩ]", "i")
                .replaceAll("[òóọỏõôồốộổỗơờớợởỡ]", "o")
                .replaceAll("[ùúụủũưừứựửữ]", "u")
                .replaceAll("[ỳýỵỷỹ]", "y")
                .replaceAll("[đ]", "d")
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }
}
