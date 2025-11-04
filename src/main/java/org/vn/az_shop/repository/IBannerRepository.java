package org.vn.az_shop.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.vn.az_shop.model.Banner;

import java.time.LocalDateTime;
import java.util.List;

public interface IBannerRepository extends JpaRepository<Banner, Long> {
    
    // Tìm banner theo trạng thái active
    List<Banner> findByIsActiveOrderBySortOrderAsc(Boolean isActive);
    
    // Tìm banner theo position và active
    List<Banner> findByPositionAndIsActiveOrderBySortOrderAsc(Integer position, Boolean isActive);

    // Tìm tất cả banner theo position (cả active và inactive)
    List<Banner> findByPositionOrderBySortOrderAsc(Integer position);
    
    // Tìm banner đang hiển thị (trong khoảng thời gian và active)
    @Query("SELECT b FROM Banner b WHERE b.isActive = true " +
           "AND (b.startDate IS NULL OR b.startDate <= :now) " +
           "AND (b.endDate IS NULL OR b.endDate >= :now) " +
           "ORDER BY b.sortOrder ASC")
    List<Banner> findActiveBannersAtTime(@Param("now") LocalDateTime now);
    
    // Tìm banner theo position và trong khoảng thời gian
    @Query("SELECT b FROM Banner b WHERE b.position = :position AND b.isActive = true " +
           "AND (b.startDate IS NULL OR b.startDate <= :now) " +
           "AND (b.endDate IS NULL OR b.endDate >= :now) " +
           "ORDER BY b.sortOrder ASC")
    List<Banner> findActiveBannersByPositionAtTime(@Param("position") Integer position, 
                                                   @Param("now") LocalDateTime now);
    
    // Search và filter banners
    @Query("SELECT b FROM Banner b WHERE " +
           "(:keyword IS NULL OR " +
           " LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           " LOWER(b.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:isActive IS NULL OR b.isActive = :isActive) " +
           "AND (:position IS NULL OR b.position = :position) " +
           "AND (:startDate IS NULL OR b.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR b.createdAt <= :endDate)")
    Page<Banner> findBannersWithFilters(@Param("keyword") String keyword,
                                       @Param("isActive") Boolean isActive,
                                       @Param("position") Integer position,
                                       @Param("startDate") LocalDateTime startDate,
                                       @Param("endDate") LocalDateTime endDate,
                                       Pageable pageable);
    
    // Đếm banner theo trạng thái
    long countByIsActive(Boolean isActive);
    
    // Đếm banner theo position
    long countByPosition(Integer position);
    
    // Tìm banner có sortOrder lớn nhất trong position (chỉ tính banner active)
    @Query("SELECT COALESCE(MAX(b.sortOrder), 0) FROM Banner b WHERE b.position = :position")
    Integer findMaxSortOrderByPosition(@Param("position") Integer position);

    // Kiểm tra sortOrder có tồn tại trong position không
    boolean existsByPositionAndSortOrder(Integer position, Integer sortOrder);

    // Tìm banner theo position và sortOrder
    List<Banner> findByPositionAndSortOrder(Integer position, Integer sortOrder);

    // Debug: Lấy tất cả sortOrder trong position để debug
    @Query("SELECT b.sortOrder FROM Banner b WHERE b.position = :position ORDER BY b.sortOrder ASC")
    List<Integer> findAllSortOrdersByPosition(@Param("position") Integer position);
}
