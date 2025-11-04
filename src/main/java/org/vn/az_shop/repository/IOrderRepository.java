package org.vn.az_shop.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.vn.az_shop.model.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface IOrderRepository extends JpaRepository<Order, Long> {
    
    // Tìm order theo order number
    Optional<Order> findByOrderNumber(String orderNumber);
    
    // Tìm order theo email khách hàng
    List<Order> findByCustomerEmailOrderByCreatedAtDesc(String customerEmail);
    
    // Tìm order theo phone khách hàng
    List<Order> findByCustomerPhoneOrderByCreatedAtDesc(String customerPhone);
    
    // Tìm order theo status
    List<Order> findByOrderStatusOrderByCreatedAtDesc(Order.OrderStatus orderStatus);
    
    // Đếm order theo ngày
    @Query("SELECT COUNT(o) FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate")
    Long countByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Tìm order với filters cho admin
    @Query("SELECT o FROM Order o WHERE " +
           "(:keyword IS NULL OR LOWER(o.customerName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "     OR LOWER(o.customerEmail) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "     OR LOWER(o.customerPhone) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "     OR LOWER(o.orderNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:status IS NULL OR o.orderStatus = :status) " +
           "AND (:fromDate IS NULL OR o.createdAt >= :fromDate) " +
           "AND (:toDate IS NULL OR o.createdAt <= :toDate)")
    Page<Order> findOrdersWithFilters(@Param("keyword") String keyword,
                                     @Param("status") Order.OrderStatus status,
                                     @Param("fromDate") LocalDateTime fromDate,
                                     @Param("toDate") LocalDateTime toDate,
                                     Pageable pageable);
    
    // Track order cho customer (cần orderNumber + email hoặc phone)
    @Query("SELECT o FROM Order o WHERE o.orderNumber = :orderNumber " +
           "AND (o.customerEmail = :contact OR o.customerPhone = :contact)")
    Optional<Order> findByOrderNumberAndCustomerContact(@Param("orderNumber") String orderNumber,
                                                       @Param("contact") String contact);
    
    // Thống kê orders theo status
    @Query("SELECT o.orderStatus, COUNT(o) FROM Order o GROUP BY o.orderStatus")
    List<Object[]> countByOrderStatus();
    
    // Thống kê doanh thu theo ngày
    @Query("SELECT DATE(o.createdAt), SUM(o.totalAmount) FROM Order o " +
           "WHERE o.orderStatus != 'CANCELLED' " +
           "GROUP BY DATE(o.createdAt) " +
           "ORDER BY DATE(o.createdAt) DESC")
    List<Object[]> getRevenueByDate();

    // Thống kê cho profit statistics
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o " +
           "WHERE o.orderStatus = 'COMPLETED' " +
           "AND o.createdAt BETWEEN :startDate AND :endDate")
    BigDecimal getTotalRevenueByDateRange(@Param("startDate") LocalDateTime startDate,
                                         @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(o) FROM Order o " +
           "WHERE o.orderStatus = 'COMPLETED' " +
           "AND o.createdAt BETWEEN :startDate AND :endDate")
    Long countCompletedOrdersByDateRange(@Param("startDate") LocalDateTime startDate,
                                        @Param("endDate") LocalDateTime endDate);

    // Thống kê đơn hàng theo trạng thái và khoảng thời gian
    @Query("SELECT o.orderStatus, COUNT(o), SUM(o.totalAmount) FROM Order o " +
           "WHERE o.createdAt BETWEEN :startDate AND :endDate " +
           "GROUP BY o.orderStatus")
    List<Object[]> getOrderStatsByStatusAndDateRange(@Param("startDate") LocalDateTime startDate,
                                                    @Param("endDate") LocalDateTime endDate);

    // Thống kê theo phương thức thanh toán
    @Query("SELECT o.paymentMethod, COUNT(o), SUM(o.totalAmount) FROM Order o " +
           "WHERE o.orderStatus = 'COMPLETED' " +
           "AND o.createdAt BETWEEN :startDate AND :endDate " +
           "GROUP BY o.paymentMethod")
    List<Object[]> getOrderStatsByPaymentMethodAndDateRange(@Param("startDate") LocalDateTime startDate,
                                                           @Param("endDate") LocalDateTime endDate);

    // Thống kê theo ngày cho biểu đồ
    @Query("SELECT DATE(o.createdAt), COUNT(o), SUM(CASE WHEN o.orderStatus = 'COMPLETED' THEN o.totalAmount ELSE 0 END), " +
           "SUM(CASE WHEN o.orderStatus = 'COMPLETED' THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN o.orderStatus = 'CANCELLED' THEN 1 ELSE 0 END) " +
           "FROM Order o " +
           "WHERE o.createdAt BETWEEN :startDate AND :endDate " +
           "GROUP BY DATE(o.createdAt) " +
           "ORDER BY DATE(o.createdAt)")
    List<Object[]> getDailyOrderStats(@Param("startDate") LocalDateTime startDate,
                                     @Param("endDate") LocalDateTime endDate);

    // Global search cho orders
    @Query("SELECT o FROM Order o WHERE " +
           "LOWER(o.orderNumber) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(o.customerName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(o.customerEmail) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(o.customerPhone) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(o.customerAddress) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Order> globalSearchOrders(@Param("query") String query, Pageable pageable);

    // Tìm kiếm customer info
    @Query("SELECT o.customerName, o.customerEmail, o.customerPhone, " +
           "COUNT(o) as orderCount, SUM(CASE WHEN o.orderStatus = 'COMPLETED' THEN o.totalAmount ELSE 0 END) as totalSpent, " +
           "MAX(o.createdAt) as lastOrderDate " +
           "FROM Order o WHERE " +
           "(LOWER(o.customerName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(o.customerEmail) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(o.customerPhone) LIKE LOWER(CONCAT('%', :query, '%'))) " +
           "GROUP BY o.customerName, o.customerEmail, o.customerPhone")
    List<Object[]> globalSearchCustomers(@Param("query") String query, Pageable pageable);
    
    // Orders cần xử lý (PENDING)
    @Query("SELECT o FROM Order o WHERE o.orderStatus = 'PENDING' ORDER BY o.createdAt ASC")
    List<Order> findPendingOrders();
    
    // Orders có thể cancel (chỉ PENDING)
    @Query("SELECT o FROM Order o WHERE o.orderStatus = 'PENDING' " +
           "AND o.orderNumber = :orderNumber " +
           "AND (o.customerEmail = :contact OR o.customerPhone = :contact)")
    Optional<Order> findCancellableOrder(@Param("orderNumber") String orderNumber,
                                        @Param("contact") String contact);
}
