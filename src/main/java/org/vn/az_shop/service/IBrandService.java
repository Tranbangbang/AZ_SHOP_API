package org.vn.az_shop.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vn.az_shop.dto.request.CreateBrandRequest;
import org.vn.az_shop.dto.request.UpdateCategoryRequest;
import org.vn.az_shop.dto.response.BrandResponse;

import java.util.List;

public interface IBrandService {
    
    // CRUD operations
    BrandResponse createBrand(CreateBrandRequest request, Long userId);
    BrandResponse updateBrand(Long brandId, CreateBrandRequest request, Long userId);
    void deleteBrand(Long brandId);
    BrandResponse getBrandById(Long brandId);
    BrandResponse getBrandBySlug(String slug);
    
    // List operations
    List<BrandResponse> getAllBrands();
    List<BrandResponse> getActiveBrands();
    Page<BrandResponse> getBrandsWithFilters(String keyword, Boolean isActive, Pageable pageable);
    
    // Utility operations
    BrandResponse toggleBrandStatus(Long brandId, Long userId);
    void updateBrandSortOrder(Long brandId, Integer newSortOrder, Long userId);
    
    // Statistics
    long getTotalBrands();
    long getActiveBrandsCount();
}
