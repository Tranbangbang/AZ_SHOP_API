package org.vn.az_shop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vn.az_shop.model.OrderStatusHistory;

import java.util.List;

@Repository
public interface IOrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long> {
    
    // Lấy lịch sử thay đổi status của order
    List<OrderStatusHistory> findByOrderIdOrderByCreatedAtAsc(Long orderId);
    
    // Lấy lịch sử thay đổi theo người thay đổi
    List<OrderStatusHistory> findByChangedByOrderByCreatedAtDesc(String changedBy);
    
    // Lấy lịch sử thay đổi theo status mới
    List<OrderStatusHistory> findByNewStatusOrderByCreatedAtDesc(String newStatus);

    // Delete status history by order ID
    void deleteByOrderId(Long orderId);
}
