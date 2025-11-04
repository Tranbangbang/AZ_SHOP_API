package org.vn.az_shop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.vn.az_shop.model.OrderItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;

@Repository
public interface IOrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    // Tìm order items theo order ID
    List<OrderItem> findByOrderIdOrderByCreatedAtAsc(Long orderId);
    
    // Tìm order items theo product ID
    List<OrderItem> findByProductIdOrderByCreatedAtDesc(Long productId);

    // Đếm số order items theo product ID
    long countByProductId(Long productId);



    // Delete order items by order ID
    void deleteByOrderId(Long orderId);

    // Thống kê cho profit statistics - tính tổng cost của sản phẩm đã bán
    @Query("SELECT COALESCE(SUM(oi.quantity * p.costPrice), 0) FROM OrderItem oi " +
           "JOIN Product p ON oi.productId = p.id " +
           "JOIN oi.order o " +
           "WHERE o.orderStatus = 'COMPLETED' " +
           "AND o.createdAt BETWEEN :startDate AND :endDate " +
           "AND p.costPrice IS NOT NULL")
    BigDecimal getTotalImportCostByDateRange(@Param("startDate") LocalDateTime startDate,
                                           @Param("endDate") LocalDateTime endDate);

    // Đếm số sản phẩm unique đã bán (có trong order completed)
    @Query("SELECT COUNT(DISTINCT oi.productId) FROM OrderItem oi " +
           "JOIN oi.order o " +
           "WHERE o.orderStatus = 'COMPLETED'")
    Long countDistinctSoldProducts();

    // Top sản phẩm bán chạy
    @Query("SELECT oi.productId, p.name, p.serialNumber, " +
           "SUM(oi.quantity) as totalQuantity, SUM(oi.lineTotal) as totalRevenue, " +
           "c.name as categoryName, b.name as brandName " +
           "FROM OrderItem oi " +
           "JOIN Product p ON oi.productId = p.id " +
           "JOIN p.category c " +
           "JOIN p.brand b " +
           "JOIN oi.order o " +
           "WHERE o.orderStatus = 'COMPLETED' " +
           "GROUP BY oi.productId, p.name, p.serialNumber, c.name, b.name " +
           "ORDER BY totalQuantity DESC")
    List<Object[]> getTopSellingProducts(Pageable pageable);
}
