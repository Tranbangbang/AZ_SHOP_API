package org.vn.az_shop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderStatisticsResponse {
    
    // Khoảng thời gian thống kê
    private LocalDate fromDate;
    private LocalDate toDate;
    
    // Thống kê đơn hàng
    private Long totalOrders;                // Tổng đơn hàng
    private Long completedOrders;            // Đơn hàng hoàn thành
    private Long processingOrders;           // Đơn hàng đang giao (APPROVED)
    private Long cancelledOrders;            // Đơn hàng đã hủy
    private Long pendingOrders;              // Đơn hàng chờ phê duyệt
    private Long rejectedOrders;             // Đơn hàng bị từ chối
    
    // Thống kê doanh thu
    private BigDecimal totalRevenue;         // Tổng doanh thu (chỉ tính completed)
    private BigDecimal averageOrderValue;    // Giá trị đơn hàng trung bình
    private BigDecimal totalShippingFee;     // Tổng phí vận chuyển
    private BigDecimal totalDiscountAmount;  // Tổng số tiền giảm giá
    
    // Tỷ lệ phần trăm
    private Double completionRate;           // Tỷ lệ hoàn thành (%)
    private Double cancellationRate;         // Tỷ lệ hủy (%)
    
    // Thống kê theo trạng thái
    private Map<String, Long> statusCount;   // Số lượng theo từng trạng thái
    
    // Thống kê theo phương thức thanh toán
    private Map<String, Long> paymentMethodCount;
    private Map<String, BigDecimal> revenueByPaymentMethod;
    
    // Thống kê theo ngày (cho biểu đồ)
    private java.util.List<DailyOrderStats> dailyStats;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DailyOrderStats {
        private LocalDate date;
        private Long orderCount;
        private BigDecimal revenue;
        private Long completedCount;
        private Long cancelledCount;
    }
}
