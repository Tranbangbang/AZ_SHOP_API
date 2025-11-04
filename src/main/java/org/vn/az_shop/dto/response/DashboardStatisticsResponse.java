package org.vn.az_shop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatisticsResponse {
    
    // Khoảng thời gian thống kê
    private LocalDate fromDate;
    private LocalDate toDate;
    
    // Các thống kê chi tiết
    private ProfitStatisticsResponse profitStatistics;
    private ProductStatisticsResponse productStatistics;
    private OrderStatisticsResponse orderStatistics;
    private ExpenseStatisticsResponse expenseStatistics;
}
