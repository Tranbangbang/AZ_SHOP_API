package org.vn.az_shop.service;

import org.vn.az_shop.dto.response.ExpenseStatisticsResponse;
import org.vn.az_shop.dto.response.OrderStatisticsResponse;
import org.vn.az_shop.dto.response.ProductStatisticsResponse;
import org.vn.az_shop.dto.response.ProfitStatisticsResponse;

import java.time.LocalDate;

public interface IStatisticsService {
    
    /**
     * Thống kê lợi nhuận theo khoảng thời gian
     * @param fromDate Từ ngày
     * @param toDate Đến ngày
     * @return ProfitStatisticsResponse
     */
    ProfitStatisticsResponse getProfitStatistics(LocalDate fromDate, LocalDate toDate);
    
    /**
     * Thống kê sản phẩm tổng quan
     * @return ProductStatisticsResponse
     */
    ProductStatisticsResponse getProductStatistics();
    
    /**
     * Thống kê đơn hàng theo khoảng thời gian
     * @param fromDate Từ ngày
     * @param toDate Đến ngày
     * @return OrderStatisticsResponse
     */
    OrderStatisticsResponse getOrderStatistics(LocalDate fromDate, LocalDate toDate);
    
    /**
     * Thống kê chi phí theo khoảng thời gian
     * @param fromDate Từ ngày
     * @param toDate Đến ngày
     * @return ExpenseStatisticsResponse
     */
    ExpenseStatisticsResponse getExpenseStatistics(LocalDate fromDate, LocalDate toDate);
}
