package org.vn.az_shop.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.vn.az_shop.dto.request.CreateCategoryRequest;
import org.vn.az_shop.dto.request.UpdateCategoryRequest;
import org.vn.az_shop.dto.response.CategoryResponse;
import org.vn.az_shop.exception.ResourceNotFoundException;
import org.vn.az_shop.model.Account;
import org.vn.az_shop.model.Category;
import org.vn.az_shop.repository.IAccountRepository;
import org.vn.az_shop.repository.ICategoryRepository;
import org.vn.az_shop.service.ICategoryService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class CategoryServiceImpl implements ICategoryService {

    @Autowired
    private ICategoryRepository categoryRepository;

    @Autowired
    private IAccountRepository accountRepository;

    @Override
    public CategoryResponse createCategory(CreateCategoryRequest request, Long userId) {
        try {
            log.info("Creating category: {}", request.getName());

            Account user = accountRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

            // Generate slug
            String slug = generateSlug(request.getName());

            // Check slug exists
            if (categoryRepository.existsBySlug(slug)) {
                slug = slug + "-" + System.currentTimeMillis();
            }

            // Auto-assign sortOrder if not provided
            Integer sortOrder = request.getSortOrder();
            if (sortOrder == null || sortOrder <= 0) {
                sortOrder = categoryRepository.findMaxSortOrder() + 1;
            }

            Category category = Category.builder()
                    .name(request.getName())
                    .slug(slug)
                    .description(request.getDescription())
                    .imageUrl(request.getImageUrl())
                    .parentId(request.getParentId())
                    .sortOrder(sortOrder)
                    .isActive(request.getIsActive())
                    .build();

            Category savedCategory = categoryRepository.save(category);
            log.info("Category created successfully with ID: {}", savedCategory.getId());

            return convertToCategoryResponse(savedCategory);

        } catch (Exception e) {
            log.error("Error creating category", e);
            throw new RuntimeException("Đã xảy ra lỗi khi tạo danh mục: " + e.getMessage());
        }
    }

    @Override
    public CategoryResponse updateCategory(Long categoryId, UpdateCategoryRequest request, Long userId) {
        try {
            log.info("Updating category with ID: {}", categoryId);

            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục"));

            Account user = accountRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

            // Update fields
            category.setName(request.getName());
            category.setDescription(request.getDescription());
            category.setImageUrl(request.getImageUrl());
            category.setParentId(request.getParentId());
            category.setIsActive(request.getIsActive());

            if (request.getSortOrder() != null) {
                category.setSortOrder(request.getSortOrder());
            }

            // Update slug if name changed
            String newSlug = generateSlug(request.getName());
            if (!newSlug.equals(category.getSlug())) {
                if (categoryRepository.existsBySlug(newSlug)) {
                    newSlug = newSlug + "-" + System.currentTimeMillis();
                }
                category.setSlug(newSlug);
            }

            Category updatedCategory = categoryRepository.save(category);
            log.info("Category updated successfully with ID: {}", updatedCategory.getId());

            return convertToCategoryResponse(updatedCategory);

        } catch (ResourceNotFoundException e) {
            log.error("Category not found", e);
            throw e;
        } catch (Exception e) {
            log.error("Error updating category", e);
            throw new RuntimeException("Đã xảy ra lỗi khi cập nhật danh mục: " + e.getMessage());
        }
    }

    @Override
    public void deleteCategory(Long categoryId) {
        try {
            log.info("Deleting category with ID: {}", categoryId);

            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục"));

            // Check if category has products
            long productCount = categoryRepository.countProductsByCategory(categoryId);
            if (productCount > 0) {
                throw new RuntimeException("Không thể xóa danh mục đang có sản phẩm");
            }

            // Check if category has children
            List<Category> children = categoryRepository.findAllChildren(categoryId);
            if (!children.isEmpty()) {
                throw new RuntimeException("Không thể xóa danh mục đang có danh mục con");
            }

            categoryRepository.delete(category);
            log.info("Category deleted successfully with ID: {}", categoryId);

        } catch (ResourceNotFoundException e) {
            log.error("Category not found", e);
            throw e;
        } catch (Exception e) {
            log.error("Error deleting category", e);
            throw new RuntimeException("Đã xảy ra lỗi khi xóa danh mục: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục"));
        return convertToCategoryResponse(category);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryBySlug(String slug) {
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục"));
        return convertToCategoryResponse(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return categories.stream()
                .map(this::convertToCategoryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {
        List<Category> categories = categoryRepository.findByIsActiveOrderBySortOrderAsc(true);
        return categories.stream()
                .map(this::convertToCategoryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getParentCategories() {
        List<Category> categories = categoryRepository.findByParentIdIsNullAndIsActiveOrderBySortOrderAsc(true);
        return categories.stream()
                .map(this::convertToCategoryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getChildCategories(Long parentId) {
        List<Category> categories = categoryRepository.findByParentIdAndIsActiveOrderBySortOrderAsc(parentId, true);
        return categories.stream()
                .map(this::convertToCategoryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryResponse> getCategoriesWithFilters(String keyword, Boolean isActive, Pageable pageable) {
        Page<Category> categories = categoryRepository.findWithFilters(keyword, isActive, pageable);
        return categories.map(this::convertToCategoryResponse);
    }

    @Override
    public CategoryResponse toggleCategoryStatus(Long categoryId, Long userId) {
        try {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục"));

            Account user = accountRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

            category.setIsActive(!category.getIsActive());

            Category updatedCategory = categoryRepository.save(category);
            log.info("Category status toggled: ID={}, newStatus={}", categoryId, updatedCategory.getIsActive());

            return convertToCategoryResponse(updatedCategory);

        } catch (Exception e) {
            log.error("Error toggling category status", e);
            throw new RuntimeException("Đã xảy ra lỗi khi thay đổi trạng thái danh mục: " + e.getMessage());
        }
    }

    @Override
    public void updateCategorySortOrder(Long categoryId, Integer newSortOrder, Long userId) {
        try {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục"));

            Account user = accountRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

            category.setSortOrder(newSortOrder);

            categoryRepository.save(category);
            log.info("Category sort order updated: ID={}, newSortOrder={}", categoryId, newSortOrder);

        } catch (Exception e) {
            log.error("Error updating category sort order", e);
            throw new RuntimeException("Đã xảy ra lỗi khi cập nhật thứ tự danh mục: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public long getTotalCategories() {
        return categoryRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long getActiveCategoriesCount() {
        return categoryRepository.findByIsActiveOrderBySortOrderAsc(true).size();
    }

    // Helper methods
    private CategoryResponse convertToCategoryResponse(Category category) {
        CategoryResponse.CategoryResponseBuilder builder = CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .imageUrl(category.getImageUrl())
                .parentId(category.getParentId())
                .sortOrder(category.getSortOrder())
                .isActive(category.getIsActive())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt());

        if (category.getParent() != null) {
            builder.parentName(category.getParent().getName());
        }

        // Add product count
        try {
            long productCount = categoryRepository.countProductsByCategory(category.getId());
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
