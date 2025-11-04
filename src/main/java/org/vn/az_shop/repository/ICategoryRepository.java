package org.vn.az_shop.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.vn.az_shop.model.Category;

import java.util.List;
import java.util.Optional;

@Repository
public interface ICategoryRepository extends JpaRepository<Category, Long> {
    
    // Tìm theo slug
    Optional<Category> findBySlug(String slug);
    
    // Kiểm tra slug có tồn tại không
    boolean existsBySlug(String slug);
    
    // Tìm theo trạng thái active
    List<Category> findByIsActiveOrderBySortOrderAsc(Boolean isActive);
    
    // Tìm danh mục cha (parent_id = null)
    List<Category> findByParentIdIsNullAndIsActiveOrderBySortOrderAsc(Boolean isActive);
    
    // Tìm danh mục con theo parent_id
    List<Category> findByParentIdAndIsActiveOrderBySortOrderAsc(Long parentId, Boolean isActive);
    
    // Tìm theo tên (tìm kiếm)
    @Query("SELECT c FROM Category c WHERE c.name LIKE %:keyword% AND c.isActive = :isActive ORDER BY c.sortOrder ASC")
    List<Category> findByNameContainingAndIsActive(@Param("keyword") String keyword, @Param("isActive") Boolean isActive);
    
    // Phân trang với tìm kiếm
    @Query("SELECT c FROM Category c WHERE " +
           "(:keyword IS NULL OR c.name LIKE %:keyword% OR c.description LIKE %:keyword%) " +
           "AND (:isActive IS NULL OR c.isActive = :isActive) " +
           "ORDER BY c.sortOrder ASC, c.createdAt DESC")
    Page<Category> findWithFilters(@Param("keyword") String keyword, 
                                  @Param("isActive") Boolean isActive, 
                                  Pageable pageable);
    
    // Đếm số sản phẩm trong danh mục
    @Query("SELECT COUNT(p) FROM Product p WHERE p.category.id = :categoryId")
    long countProductsByCategory(@Param("categoryId") Long categoryId);
    
    // Tìm sortOrder lớn nhất
    @Query("SELECT COALESCE(MAX(c.sortOrder), 0) FROM Category c")
    Integer findMaxSortOrder();
    
    // Tìm theo parent và kiểm tra trùng tên
    boolean existsByNameAndParentId(String name, Long parentId);
    
    // Tìm tất cả danh mục con (recursive)
    @Query("SELECT c FROM Category c WHERE c.parentId = :parentId")
    List<Category> findAllChildren(@Param("parentId") Long parentId);

    // Global search cho categories
    @Query("SELECT c FROM Category c WHERE " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(c.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Category> globalSearchCategories(@Param("query") String query, Pageable pageable);
}
