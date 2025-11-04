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
public class ExpenseStatisticsResponse {
    
    // Khoảng thời gian thống kê
    private LocalDate fromDate;
    private LocalDate toDate;
    
    // Tổng chi phí
    private BigDecimal totalExpenses;        // Tổng chi phí
    
    // Chi phí theo loại
    private BigDecimal shippingExpenses;     // Vận chuyển
    private BigDecimal packagingExpenses;    // Đóng gói
    private BigDecimal processingExpenses;   // Xử lý
    private BigDecimal marketingExpenses;    // Marketing
    private BigDecimal otherExpenses;        // Khác
    
    // Tỷ lệ phần trăm theo loại
    private Double shippingPercentage;       // % Vận chuyển
    private Double packagingPercentage;      // % Đóng gói
    private Double processingPercentage;     // % Xử lý
    private Double marketingPercentage;      // % Marketing
    private Double otherPercentage;          // % Khác
    
    // Thống kê chi tiết theo loại
    private Map<String, ExpenseTypeStats> expenseByType;
    
    // Thống kê theo ngày (cho biểu đồ)
    private java.util.List<DailyExpenseStats> dailyStats;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ExpenseTypeStats {
        private String expenseType;
        private BigDecimal totalAmount;
        private Long transactionCount;
        private BigDecimal averageAmount;
        private Double percentage;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DailyExpenseStats {
        private LocalDate date;
        private BigDecimal totalAmount;
        private Long transactionCount;
        private Map<String, BigDecimal> amountByType;
    }
}
