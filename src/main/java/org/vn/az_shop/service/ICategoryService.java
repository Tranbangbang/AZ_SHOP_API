package org.vn.az_shop.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vn.az_shop.dto.request.CreateCategoryRequest;
import org.vn.az_shop.dto.request.UpdateCategoryRequest;
import org.vn.az_shop.dto.response.CategoryResponse;

import java.util.List;

public interface ICategoryService {
    
    // CRUD operations
    CategoryResponse createCategory(CreateCategoryRequest request, Long userId);
    CategoryResponse updateCategory(Long categoryId, UpdateCategoryRequest request, Long userId);
    void deleteCategory(Long categoryId);
    CategoryResponse getCategoryById(Long categoryId);
    CategoryResponse getCategoryBySlug(String slug);
    
    // List operations
    List<CategoryResponse> getAllCategories();
    List<CategoryResponse> getActiveCategories();
    List<CategoryResponse> getParentCategories();
    List<CategoryResponse> getChildCategories(Long parentId);
    Page<CategoryResponse> getCategoriesWithFilters(String keyword, Boolean isActive, Pageable pageable);
    
    // Utility operations
    CategoryResponse toggleCategoryStatus(Long categoryId, Long userId);
    void updateCategorySortOrder(Long categoryId, Integer newSortOrder, Long userId);
    
    // Statistics
    long getTotalCategories();
    long getActiveCategoriesCount();
}
