package org.vn.az_shop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.vn.az_shop.dto.response.*;
import org.vn.az_shop.service.IStatisticsService;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin/statistics")
@Tag(name = "Statistics Management", description = "API thống kê dành cho Admin")
@PreAuthorize("hasAuthority('ADMIN')")
@Slf4j
public class StatisticsController {

    @Autowired
    private IStatisticsService statisticsService;

    @GetMapping("/profit")
    @Operation(summary = "Thống kê lợi nhuận", 
               description = "Lấy thống kê lợi nhuận theo khoảng thời gian - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<ProfitStatisticsResponse>> getProfitStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            log.info("Getting profit statistics from {} to {}", fromDate, toDate);
            
            // Validate date range
            if (fromDate.isAfter(toDate)) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Ngày bắt đầu không được sau ngày kết thúc"));
            }
            
            ProfitStatisticsResponse response = statisticsService.getProfitStatistics(fromDate, toDate);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thống kê lợi nhuận thành công"));
            
        } catch (Exception e) {
            log.error("Error getting profit statistics", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/products")
    @Operation(summary = "Thống kê sản phẩm", 
               description = "Lấy thống kê tổng quan về sản phẩm - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<ProductStatisticsResponse>> getProductStatistics() {
        try {
            log.info("Getting product statistics");
            
            ProductStatisticsResponse response = statisticsService.getProductStatistics();
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thống kê sản phẩm thành công"));
            
        } catch (Exception e) {
            log.error("Error getting product statistics", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/orders")
    @Operation(summary = "Thống kê đơn hàng", 
               description = "Lấy thống kê đơn hàng theo khoảng thời gian - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<OrderStatisticsResponse>> getOrderStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            log.info("Getting order statistics from {} to {}", fromDate, toDate);
            
            // Validate date range
            if (fromDate.isAfter(toDate)) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Ngày bắt đầu không được sau ngày kết thúc"));
            }
            
            OrderStatisticsResponse response = statisticsService.getOrderStatistics(fromDate, toDate);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thống kê đơn hàng thành công"));
            
        } catch (Exception e) {
            log.error("Error getting order statistics", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/expenses")
    @Operation(summary = "Thống kê chi phí", 
               description = "Lấy thống kê chi phí theo khoảng thời gian - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<ExpenseStatisticsResponse>> getExpenseStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            log.info("Getting expense statistics from {} to {}", fromDate, toDate);
            
            // Validate date range
            if (fromDate.isAfter(toDate)) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Ngày bắt đầu không được sau ngày kết thúc"));
            }
            
            ExpenseStatisticsResponse response = statisticsService.getExpenseStatistics(fromDate, toDate);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thống kê chi phí thành công"));
            
        } catch (Exception e) {
            log.error("Error getting expense statistics", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Dashboard tổng quan", 
               description = "Lấy thống kê tổng quan cho dashboard - Chỉ ADMIN")
    public ResponseEntity<ApiResponse<DashboardStatisticsResponse>> getDashboardStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            // Default to last 30 days if not specified
            if (fromDate == null) {
                fromDate = LocalDate.now().minusDays(30);
            }
            if (toDate == null) {
                toDate = LocalDate.now();
            }
            
            log.info("Getting dashboard statistics from {} to {}", fromDate, toDate);
            
            // Validate date range
            if (fromDate.isAfter(toDate)) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Ngày bắt đầu không được sau ngày kết thúc"));
            }
            
            // Get all statistics
            ProfitStatisticsResponse profitStats = statisticsService.getProfitStatistics(fromDate, toDate);
            ProductStatisticsResponse productStats = statisticsService.getProductStatistics();
            OrderStatisticsResponse orderStats = statisticsService.getOrderStatistics(fromDate, toDate);
            ExpenseStatisticsResponse expenseStats = statisticsService.getExpenseStatistics(fromDate, toDate);
            
            DashboardStatisticsResponse response = DashboardStatisticsResponse.builder()
                .fromDate(fromDate)
                .toDate(toDate)
                .profitStatistics(profitStats)
                .productStatistics(productStats)
                .orderStatistics(orderStats)
                .expenseStatistics(expenseStats)
                .build();
            
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thống kê dashboard thành công"));
            
        } catch (Exception e) {
            log.error("Error getting dashboard statistics", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
