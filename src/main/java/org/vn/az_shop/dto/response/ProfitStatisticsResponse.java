package org.vn.az_shop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfitStatisticsResponse {
    
    // Khoảng thời gian thống kê
    private LocalDate fromDate;
    private LocalDate toDate;
    
    // Thống kê lợi nhuận
    private BigDecimal totalImportCost;      // Tổng tiền nhập (cost_price * quantity_sold)
    private BigDecimal totalRevenue;         // Tổng tiền bán (từ orders completed)
    private BigDecimal totalExpenses;        // Tổng chi phí (từ bảng expenses)
    private BigDecimal grossProfit;          // Lợi nhuận gộp (revenue - import_cost)
    private BigDecimal netProfit;            // Lợi nhuận ròng (gross_profit - expenses)
    
    // Tỷ lệ phần trăm
    private Double grossProfitMargin;        // Tỷ lệ lợi nhuận gộp (%)
    private Double netProfitMargin;          // Tỷ lệ lợi nhuận ròng (%)
    
    // Thống kê bổ sung
    private Long totalCompletedOrders;       // Số đơn hàng hoàn thành
    private BigDecimal averageOrderValue;    // Giá trị đơn hàng trung bình
}
