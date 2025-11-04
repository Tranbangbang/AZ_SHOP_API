package org.vn.az_shop.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.vn.az_shop.model.Brand;

import java.util.List;
import java.util.Optional;

@Repository
public interface IBrandRepository extends JpaRepository<Brand, Long> {
    
    // Tìm theo slug
    Optional<Brand> findBySlug(String slug);
    
    // Kiểm tra slug có tồn tại không
    boolean existsBySlug(String slug);
    
    // Kiểm tra tên có tồn tại không
    boolean existsByName(String name);
    
    // Tìm theo trạng thái active
    List<Brand> findByIsActiveOrderBySortOrderAsc(Boolean isActive);
    
    // Tìm theo tên (tìm kiếm)
    @Query("SELECT b FROM Brand b WHERE b.name LIKE %:keyword% AND b.isActive = :isActive ORDER BY b.sortOrder ASC")
    List<Brand> findByNameContainingAndIsActive(@Param("keyword") String keyword, @Param("isActive") Boolean isActive);
    
    // Phân trang với tìm kiếm
    @Query("SELECT b FROM Brand b WHERE " +
           "(:keyword IS NULL OR b.name LIKE %:keyword% OR b.description LIKE %:keyword%) " +
           "AND (:isActive IS NULL OR b.isActive = :isActive) " +
           "ORDER BY b.sortOrder ASC, b.createdAt DESC")
    Page<Brand> findWithFilters(@Param("keyword") String keyword, 
                               @Param("isActive") Boolean isActive, 
                               Pageable pageable);
    
    // Đếm số sản phẩm theo brand
    @Query("SELECT COUNT(p) FROM Product p WHERE p.brand.id = :brandId")
    long countProductsByBrand(@Param("brandId") Long brandId);
    
    // Tìm sortOrder lớn nhất
    @Query("SELECT COALESCE(MAX(b.sortOrder), 0) FROM Brand b")
    Integer findMaxSortOrder();
    
    // Top brands có nhiều sản phẩm nhất
    @Query("SELECT b FROM Brand b JOIN b.products p WHERE b.isActive = true " +
           "GROUP BY b ORDER BY COUNT(p) DESC")
    List<Brand> findTopBrandsByProductCount(Pageable pageable);

    // Global search cho brands
    @Query("SELECT b FROM Brand b WHERE " +
           "LOWER(b.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(b.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Brand> globalSearchBrands(@Param("query") String query, Pageable pageable);
}
