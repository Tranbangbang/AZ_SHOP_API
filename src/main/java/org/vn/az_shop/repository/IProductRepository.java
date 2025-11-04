package org.vn.az_shop.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.vn.az_shop.model.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface IProductRepository extends JpaRepository<Product, Long> {
    
    // Tìm theo serial number
    Optional<Product> findBySerialNumber(String serialNumber);

    // Tìm sản phẩm có tên chứa keyword (không phân biệt hoa thường)
    List<Product> findByNameContainingIgnoreCase(String keyword);


    // Kiểm tra serial number có tồn tại không
    boolean existsBySerialNumber(String serialNumber);
    
    // Tìm theo trạng thái
    List<Product> findByStatusOrderByCreatedAtDesc(Product.ProductStatus status);
    
    // Tìm theo danh mục
    Page<Product> findByCategoryIdAndStatusOrderByCreatedAtDesc(Long categoryId, Product.ProductStatus status, Pageable pageable);
    
    // Tìm theo brand
    Page<Product> findByBrandIdAndStatusOrderByCreatedAtDesc(Long brandId, Product.ProductStatus status, Pageable pageable);
    
    // Tìm sản phẩm nổi bật
    List<Product> findByIsFeaturedAndStatusOrderByCreatedAtDesc(Boolean isFeatured, Product.ProductStatus status);
    
    // Tìm kiếm sản phẩm (loại trừ DELETED)
    @Query("SELECT p FROM Product p WHERE p.status != 'DELETED' " +
           "AND (:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "     OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "     OR LOWER(p.serialNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:categoryId IS NULL OR p.category.id = :categoryId) " +
           "AND (:brandId IS NULL OR p.brand.id = :brandId) " +
           "AND (:status IS NULL OR p.status = :status) " +
           "AND (:minPrice IS NULL OR p.sellingPrice >= :minPrice) " +
           "AND (:maxPrice IS NULL OR p.sellingPrice <= :maxPrice)" +
            "ORDER BY p.createdAt DESC")  // Sắp xếp theo createdAt giảm dần
    Page<Product> findWithFilters(@Param("keyword") String keyword,
                                 @Param("categoryId") Long categoryId,
                                 @Param("brandId") Long brandId,
                                 @Param("status") Product.ProductStatus status,
                                 @Param("minPrice") BigDecimal minPrice,
                                 @Param("maxPrice") BigDecimal maxPrice,
                                 Pageable pageable);

    // Public API với bộ lọc nâng cao (featured, latest + fixed attributes)
    @Query("SELECT p FROM Product p WHERE p.status = 'ACTIVE' " +
           "AND (:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "     OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:categoryId IS NULL OR p.category.id = :categoryId) " +
           "AND (:brandId IS NULL OR p.brand.id = :brandId) " +
           "AND (:minPrice IS NULL OR p.sellingPrice >= :minPrice) " +
           "AND (:maxPrice IS NULL OR p.sellingPrice <= :maxPrice) " +
           "AND (:isFeatured IS NULL OR p.isFeatured = :isFeatured) " +
           "AND (:screenSize IS NULL OR LOWER(p.screenSize) LIKE LOWER(CONCAT('%', :screenSize, '%'))) " +
           "AND (:caseMaterial IS NULL OR LOWER(p.caseMaterial) LIKE LOWER(CONCAT('%', :caseMaterial, '%'))) " +
           "AND (:color IS NULL OR LOWER(p.color) LIKE LOWER(CONCAT('%', :color, '%'))) " +
           "AND (:version IS NULL OR LOWER(p.version) LIKE LOWER(CONCAT('%', :version, '%'))) " +
           "AND (:modelV1 IS NULL OR LOWER(p.modelV1) LIKE LOWER(CONCAT('%', :modelV1, '%')))")
    Page<Product> findPublicProductsWithAdvancedFilters(@Param("keyword") String keyword,
                                                       @Param("categoryId") Long categoryId,
                                                       @Param("brandId") Long brandId,
                                                       @Param("minPrice") BigDecimal minPrice,
                                                       @Param("maxPrice") BigDecimal maxPrice,
                                                       @Param("isFeatured") Boolean isFeatured,
                                                       @Param("screenSize") String screenSize,
                                                       @Param("caseMaterial") String caseMaterial,
                                                       @Param("color") String color,
                                                       @Param("version") String version,
                                                       @Param("modelV1") String modelV1,
                                                       Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.status = 'ACTIVE' " +
            "AND (:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "     OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:categoryId IS NULL OR p.category.id = :categoryId) " +
            "AND (:brandId IS NULL OR p.brand.id = :brandId) " +
            "AND (:minPrice IS NULL OR p.sellingPrice >= :minPrice) " +
            "AND (:maxPrice IS NULL OR p.sellingPrice <= :maxPrice) " +
            "AND (:isFeatured IS NULL OR p.isFeatured = :isFeatured) " +
            "AND (:screenSizes IS NULL OR LOWER(p.screenSize) IN :screenSizes) " +
            "AND (:caseMaterials IS NULL OR LOWER(p.caseMaterial) IN :caseMaterials) " +
            "AND (:colors IS NULL OR LOWER(p.color) IN :colors) " +
            "AND (:versions IS NULL OR LOWER(p.version) IN :versions) " +
            "AND (:modelV1s IS NULL OR LOWER(p.modelV1) IN :modelV1s)")
    Page<Product> findPublicProductsWithAdvancedFiltersV1(
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            @Param("brandId") Long brandId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("isFeatured") Boolean isFeatured,
            @Param("screenSizes") List<String> screenSizes,  // Thay đổi sang List
            @Param("caseMaterials") List<String> caseMaterials,  // Thay đổi sang List
            @Param("colors") List<String> colors,  // Thay đổi sang List
            @Param("versions") List<String> versions,  // Thay đổi sang List
            @Param("modelV1s") List<String> modelV1s,  // Thay đổi sang List
            Pageable pageable);




    // Apple Watch classification - Using JPQL for proper field mapping
    @Query("SELECT p FROM Product p " +
           "WHERE p.status = 'ACTIVE' " +
           "AND (LOWER(p.caseMaterial) LIKE '%thép%' " +
           "     OR LOWER(p.color) LIKE '%hồng%')")
    Page<Product> findAppleWatchFashion(Pageable pageable);

    @Query("SELECT p FROM Product p " +
           "WHERE p.status = 'ACTIVE' " +
           "AND (LOWER(p.modelV1) LIKE '%ultra%' OR " +
           "     LOWER(p.modelV1) LIKE '%se1%' OR " +
           "     LOWER(p.modelV1) LIKE '%se2%')")
    Page<Product> findAppleWatchSport(Pageable pageable);

    // Sản phẩm liên quan (cùng danh mục, khác id)
    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId AND p.id != :productId AND p.status = :status ORDER BY p.createdAt DESC")
    List<Product> findRelatedProducts(@Param("categoryId") Long categoryId, 
                                     @Param("productId") Long productId, 
                                     @Param("status") Product.ProductStatus status, 
                                     Pageable pageable);
    
    // Sản phẩm xem nhiều nhất
    List<Product> findTop10ByStatusOrderByViewCountDesc(Product.ProductStatus status);
    
    // Cập nhật view count
    @Modifying
    @Query("UPDATE Product p SET p.viewCount = p.viewCount + 1 WHERE p.id = :productId")
    void incrementViewCount(@Param("productId") Long productId);
    
    // Thống kê theo trạng thái
    @Query("SELECT p.status, COUNT(p) FROM Product p GROUP BY p.status")
    List<Object[]> countByStatus();
    
    // Thống kê theo danh mục
    @Query("SELECT c.name, COUNT(p) FROM Product p JOIN p.category c GROUP BY c.name ORDER BY COUNT(p) DESC")
    List<Object[]> countByCategory();
    
    // Thống kê theo brand
    @Query("SELECT b.name, COUNT(p) FROM Product p JOIN p.brand b GROUP BY b.name ORDER BY COUNT(p) DESC")
    List<Object[]> countByBrand();

    // Global search cho products
    @Query("SELECT p FROM Product p WHERE p.status != 'DELETED' AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.serialNumber) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.category.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.brand.name) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Product> globalSearchProducts(@Param("query") String query, Pageable pageable);
    
    // Tìm sản phẩm theo khoảng giá
    @Query("SELECT p FROM Product p WHERE p.sellingPrice BETWEEN :minPrice AND :maxPrice AND p.status = :status ORDER BY p.sellingPrice ASC")
    List<Product> findByPriceRange(@Param("minPrice") BigDecimal minPrice, 
                                  @Param("maxPrice") BigDecimal maxPrice, 
                                  @Param("status") Product.ProductStatus status);
    
    // Sản phẩm mới nhất
    List<Product> findTop10ByStatusOrderByCreatedAtDesc(Product.ProductStatus status);
    
    // Sản phẩm có giảm giá
    @Query("SELECT p FROM Product p WHERE p.discountPercent > 0 AND p.status = :status ORDER BY p.discountPercent DESC")
    List<Product> findProductsWithDiscount(@Param("status") Product.ProductStatus status, Pageable pageable);
}
