package org.vn.az_shop.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.vn.az_shop.dto.response.ExpenseStatisticsResponse;
import org.vn.az_shop.dto.response.OrderStatisticsResponse;
import org.vn.az_shop.dto.response.ProductStatisticsResponse;
import org.vn.az_shop.dto.response.ProfitStatisticsResponse;
import org.vn.az_shop.model.Order;
import org.vn.az_shop.repository.IExpenseRepository;
import org.vn.az_shop.repository.IOrderItemRepository;
import org.vn.az_shop.repository.IOrderRepository;
import org.vn.az_shop.repository.IProductRepository;
import org.vn.az_shop.service.IStatisticsService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.Comparator;

@Service
@Slf4j
@Transactional(readOnly = true)
public class StatisticsServiceImpl implements IStatisticsService {

    @Autowired
    private IOrderRepository orderRepository;
    
    @Autowired
    private IOrderItemRepository orderItemRepository;
    
    @Autowired
    private IProductRepository productRepository;
    
    @Autowired
    private IExpenseRepository expenseRepository;

    @Override
    public ProfitStatisticsResponse getProfitStatistics(LocalDate fromDate, LocalDate toDate) {
        try {
            log.info("Getting profit statistics from {} to {}", fromDate, toDate);
            
            LocalDateTime startDateTime = fromDate.atStartOfDay();
            LocalDateTime endDateTime = toDate.atTime(LocalTime.MAX);
            
            // 1. Tính tổng doanh thu từ đơn hàng hoàn thành
            BigDecimal totalRevenue = getTotalRevenue(startDateTime, endDateTime);
            
            // 2. Tính tổng chi phí nhập hàng (cost_price * quantity_sold)
            BigDecimal totalImportCost = getTotalImportCost(startDateTime, endDateTime);
            
            // 3. Tính tổng chi phí vận hành
            BigDecimal totalExpenses = getTotalExpenses(startDateTime, endDateTime);
            
            // 4. Tính lợi nhuận
            BigDecimal grossProfit = totalRevenue.subtract(totalImportCost);
            BigDecimal netProfit = grossProfit.subtract(totalExpenses);
            
            // 5. Tính tỷ lệ phần trăm
            Double grossProfitMargin = totalRevenue.compareTo(BigDecimal.ZERO) > 0 
                ? grossProfit.divide(totalRevenue, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue()
                : 0.0;
                
            Double netProfitMargin = totalRevenue.compareTo(BigDecimal.ZERO) > 0
                ? netProfit.divide(totalRevenue, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue()
                : 0.0;
            
            // 6. Thống kê bổ sung
            Long totalCompletedOrders = getTotalCompletedOrders(startDateTime, endDateTime);
            BigDecimal averageOrderValue = totalCompletedOrders > 0 
                ? totalRevenue.divide(BigDecimal.valueOf(totalCompletedOrders), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
            
            return ProfitStatisticsResponse.builder()
                .fromDate(fromDate)
                .toDate(toDate)
                .totalImportCost(totalImportCost)
                .totalRevenue(totalRevenue)
                .totalExpenses(totalExpenses)
                .grossProfit(grossProfit)
                .netProfit(netProfit)
                .grossProfitMargin(grossProfitMargin)
                .netProfitMargin(netProfitMargin)
                .totalCompletedOrders(totalCompletedOrders)
                .averageOrderValue(averageOrderValue)
                .build();
                
        } catch (Exception e) {
            log.error("Error getting profit statistics", e);
            throw new RuntimeException("Lỗi khi lấy thống kê lợi nhuận: " + e.getMessage());
        }
    }

    @Override
    public ProductStatisticsResponse getProductStatistics() {
        try {
            log.info("Getting product statistics");
            
            // 1. Thống kê tổng quan
            Long totalProducts = productRepository.count();
            
            // 2. Sản phẩm đã bán (có trong order_items của đơn hàng completed)
            Long totalSoldProducts = getTotalSoldProducts();
            
            // 3. Sản phẩm tồn kho
            Long totalInventoryProducts = totalProducts - totalSoldProducts;
            
            // 4. Tỷ lệ phần trăm
            Double soldPercentage = totalProducts > 0 
                ? (totalSoldProducts.doubleValue() / totalProducts.doubleValue()) * 100
                : 0.0;
            Double inventoryPercentage = 100.0 - soldPercentage;
            
            // 5. Thống kê theo trạng thái
            Map<String, Long> statusCount = getProductCountByStatus();
            
            // 6. Thống kê theo danh mục
            Map<String, Long> categoryCount = getProductCountByCategory();
            
            // 7. Thống kê theo thương hiệu
            Map<String, Long> brandCount = getProductCountByBrand();
            
            // 8. Top sản phẩm bán chạy
            List<ProductStatisticsResponse.TopSellingProduct> topSellingProducts = getTopSellingProducts();
            
            return ProductStatisticsResponse.builder()
                .totalProducts(totalProducts)
                .totalSoldProducts(totalSoldProducts)
                .totalInventoryProducts(totalInventoryProducts)
                .soldPercentage(soldPercentage)
                .inventoryPercentage(inventoryPercentage)
                .statusCount(statusCount)
                .categoryCount(categoryCount)
                .brandCount(brandCount)
                .topSellingProducts(topSellingProducts)
                .build();
                
        } catch (Exception e) {
            log.error("Error getting product statistics", e);
            throw new RuntimeException("Lỗi khi lấy thống kê sản phẩm: " + e.getMessage());
        }
    }

    // Helper methods implementation
    private BigDecimal getTotalRevenue(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        BigDecimal revenue = orderRepository.getTotalRevenueByDateRange(startDateTime, endDateTime);
        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    private BigDecimal getTotalImportCost(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        BigDecimal importCost = orderItemRepository.getTotalImportCostByDateRange(startDateTime, endDateTime);
        return importCost != null ? importCost : BigDecimal.ZERO;
    }

    private BigDecimal getTotalExpenses(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        BigDecimal expenses = expenseRepository.getTotalExpensesByDateRange(startDateTime, endDateTime);
        return expenses != null ? expenses : BigDecimal.ZERO;
    }

    private Long getTotalCompletedOrders(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        Long count = orderRepository.countCompletedOrdersByDateRange(startDateTime, endDateTime);
        return count != null ? count : 0L;
    }
    
    private Long getTotalSoldProducts() {
        Long count = orderItemRepository.countDistinctSoldProducts();
        return count != null ? count : 0L;
    }

    private Map<String, Long> getProductCountByStatus() {
        List<Object[]> results = productRepository.countByStatus();
        Map<String, Long> statusCount = new HashMap<>();

        for (Object[] result : results) {
            String status = result[0].toString();
            Long count = ((Number) result[1]).longValue();
            statusCount.put(status, count);
        }

        return statusCount;
    }

    private Map<String, Long> getProductCountByCategory() {
        List<Object[]> results = productRepository.countByCategory();
        Map<String, Long> categoryCount = new HashMap<>();

        for (Object[] result : results) {
            String category = result[0].toString();
            Long count = ((Number) result[1]).longValue();
            categoryCount.put(category, count);
        }

        return categoryCount;
    }

    private Map<String, Long> getProductCountByBrand() {
        List<Object[]> results = productRepository.countByBrand();
        Map<String, Long> brandCount = new HashMap<>();

        for (Object[] result : results) {
            String brand = result[0].toString();
            Long count = ((Number) result[1]).longValue();
            brandCount.put(brand, count);
        }

        return brandCount;
    }

    private List<ProductStatisticsResponse.TopSellingProduct> getTopSellingProducts() {
        org.springframework.data.domain.Pageable pageable =
            org.springframework.data.domain.PageRequest.of(0, 10);
        List<Object[]> results = orderItemRepository.getTopSellingProducts(pageable);

        return results.stream().map(result ->
            ProductStatisticsResponse.TopSellingProduct.builder()
                .productId(((Number) result[0]).longValue())
                .productName(result[1].toString())
                .serialNumber(result[2].toString())
                .totalQuantitySold(((Number) result[3]).intValue())
                .totalRevenue((BigDecimal) result[4])
                .categoryName(result[5].toString())
                .brandName(result[6].toString())
                .build()
        ).collect(Collectors.toList());
    }

    @Override
    public OrderStatisticsResponse getOrderStatistics(LocalDate fromDate, LocalDate toDate) {
        try {
            log.info("Getting order statistics from {} to {}", fromDate, toDate);

            LocalDateTime startDateTime = fromDate.atStartOfDay();
            LocalDateTime endDateTime = toDate.atTime(LocalTime.MAX);

            // 1. Thống kê theo trạng thái
            List<Object[]> statusResults = orderRepository.getOrderStatsByStatusAndDateRange(startDateTime, endDateTime);
            Map<String, Long> statusCount = new HashMap<>();
            Long totalOrders = 0L;
            Long completedOrders = 0L;
            Long cancelledOrders = 0L;
            Long pendingOrders = 0L;
            Long rejectedOrders = 0L;
            Long processingOrders = 0L;
            BigDecimal totalRevenue = BigDecimal.ZERO;

            for (Object[] result : statusResults) {
                String status = result[0].toString();
                Long count = ((Number) result[1]).longValue();
                BigDecimal amount = result[2] != null ? (BigDecimal) result[2] : BigDecimal.ZERO;

                statusCount.put(status, count);
                totalOrders += count;

                switch (status) {
                    case "COMPLETED":
                        completedOrders = count;
                        totalRevenue = totalRevenue.add(amount);
                        break;
                    case "CANCELLED":
                        cancelledOrders = count;
                        break;
                    case "PENDING":
                        pendingOrders = count;
                        break;
                    case "REJECTED":
                        rejectedOrders = count;
                        break;
                    case "APPROVED":
                        processingOrders = count;
                        break;
                }
            }

            // 2. Tính các thống kê khác
            BigDecimal averageOrderValue = completedOrders > 0
                ? totalRevenue.divide(BigDecimal.valueOf(completedOrders), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

            Double completionRate = totalOrders > 0
                ? (completedOrders.doubleValue() / totalOrders.doubleValue()) * 100
                : 0.0;

            Double cancellationRate = totalOrders > 0
                ? (cancelledOrders.doubleValue() / totalOrders.doubleValue()) * 100
                : 0.0;

            // 3. Thống kê theo phương thức thanh toán
            List<Object[]> paymentResults = orderRepository.getOrderStatsByPaymentMethodAndDateRange(startDateTime, endDateTime);
            Map<String, Long> paymentMethodCount = new HashMap<>();
            Map<String, BigDecimal> revenueByPaymentMethod = new HashMap<>();

            for (Object[] result : paymentResults) {
                String method = result[0].toString();
                Long count = ((Number) result[1]).longValue();
                BigDecimal amount = result[2] != null ? (BigDecimal) result[2] : BigDecimal.ZERO;

                paymentMethodCount.put(method, count);
                revenueByPaymentMethod.put(method, amount);
            }

            // 4. Thống kê theo ngày
            List<Object[]> dailyResults = orderRepository.getDailyOrderStats(startDateTime, endDateTime);
            List<OrderStatisticsResponse.DailyOrderStats> dailyStats = dailyResults.stream()
                .map(result -> OrderStatisticsResponse.DailyOrderStats.builder()
                    .date(((java.sql.Date) result[0]).toLocalDate())
                    .orderCount(((Number) result[1]).longValue())
                    .revenue(result[2] != null ? (BigDecimal) result[2] : BigDecimal.ZERO)
                    .completedCount(((Number) result[3]).longValue())
                    .cancelledCount(((Number) result[4]).longValue())
                    .build())
                .collect(Collectors.toList());

            return OrderStatisticsResponse.builder()
                .fromDate(fromDate)
                .toDate(toDate)
                .totalOrders(totalOrders)
                .completedOrders(completedOrders)
                .processingOrders(processingOrders)
                .cancelledOrders(cancelledOrders)
                .pendingOrders(pendingOrders)
                .rejectedOrders(rejectedOrders)
                .totalRevenue(totalRevenue)
                .averageOrderValue(averageOrderValue)
                .completionRate(completionRate)
                .cancellationRate(cancellationRate)
                .statusCount(statusCount)
                .paymentMethodCount(paymentMethodCount)
                .revenueByPaymentMethod(revenueByPaymentMethod)
                .dailyStats(dailyStats)
                .build();

        } catch (Exception e) {
            log.error("Error getting order statistics", e);
            throw new RuntimeException("Lỗi khi lấy thống kê đơn hàng: " + e.getMessage());
        }
    }

    @Override
    public ExpenseStatisticsResponse getExpenseStatistics(LocalDate fromDate, LocalDate toDate) {
        try {
            log.info("Getting expense statistics from {} to {}", fromDate, toDate);

            LocalDateTime startDateTime = fromDate.atStartOfDay();
            LocalDateTime endDateTime = toDate.atTime(LocalTime.MAX);

            // 1. Tổng chi phí
            BigDecimal totalExpenses = getTotalExpenses(startDateTime, endDateTime);

            // 2. Thống kê theo loại
            List<Object[]> typeResults = expenseRepository.getExpenseStatsByTypeAndDateRange(startDateTime, endDateTime);
            log.info("Found {} expense type results", typeResults.size());
            Map<String, ExpenseStatisticsResponse.ExpenseTypeStats> expenseByType = new HashMap<>();

            BigDecimal shippingExpenses = BigDecimal.ZERO;
            BigDecimal packagingExpenses = BigDecimal.ZERO;
            BigDecimal processingExpenses = BigDecimal.ZERO;
            BigDecimal marketingExpenses = BigDecimal.ZERO;
            BigDecimal otherExpenses = BigDecimal.ZERO;

            for (Object[] result : typeResults) {
                try {
                    String type = result[0].toString().toLowerCase();

                    // Handle SUM() result - could be BigDecimal or Double depending on database
                    BigDecimal amount;
                    if (result[1] instanceof BigDecimal) {
                        amount = (BigDecimal) result[1];
                    } else if (result[1] instanceof Double) {
                        Double sumDouble = (Double) result[1];
                        amount = sumDouble != null ? BigDecimal.valueOf(sumDouble) : BigDecimal.ZERO;
                    } else if (result[1] instanceof Number) {
                        amount = BigDecimal.valueOf(((Number) result[1]).doubleValue());
                    } else {
                        amount = BigDecimal.ZERO;
                    }

                    Long count = ((Number) result[2]).longValue();

                    // Handle AVG() result - could be BigDecimal or Double depending on database
                    BigDecimal average;
                    if (result[3] instanceof BigDecimal) {
                        average = (BigDecimal) result[3];
                    } else if (result[3] instanceof Double) {
                        Double avgDouble = (Double) result[3];
                        average = avgDouble != null ? BigDecimal.valueOf(avgDouble) : BigDecimal.ZERO;
                    } else if (result[3] instanceof Number) {
                        average = BigDecimal.valueOf(((Number) result[3]).doubleValue());
                    } else {
                        average = BigDecimal.ZERO;
                    }

                    log.debug("Processing expense type: {}, amount: {}, count: {}, average: {}",
                        type, amount, count, average);

                Double percentage = totalExpenses.compareTo(BigDecimal.ZERO) > 0
                    ? amount.divide(totalExpenses, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue()
                    : 0.0;

                ExpenseStatisticsResponse.ExpenseTypeStats stats = ExpenseStatisticsResponse.ExpenseTypeStats.builder()
                    .expenseType(type)
                    .totalAmount(amount)
                    .transactionCount(count)
                    .averageAmount(average)
                    .percentage(percentage)
                    .build();

                expenseByType.put(type, stats);

                // Phân loại theo các loại chính
                if (type.contains("vận chuyển") || type.contains("shipping") || type.contains("giao hàng")) {
                    shippingExpenses = shippingExpenses.add(amount);
                } else if (type.contains("đóng gói") || type.contains("packaging") || type.contains("bao bì")) {
                    packagingExpenses = packagingExpenses.add(amount);
                } else if (type.contains("xử lý") || type.contains("processing") || type.contains("vận hành")) {
                    processingExpenses = processingExpenses.add(amount);
                } else if (type.contains("marketing") || type.contains("quảng cáo") || type.contains("khuyến mãi")) {
                    marketingExpenses = marketingExpenses.add(amount);
                } else {
                    otherExpenses = otherExpenses.add(amount);
                }
                } catch (Exception e) {
                    log.error("Error processing expense type result: {}", e.getMessage(), e);
                    throw e;
                }
            }

            // 3. Tính tỷ lệ phần trăm theo loại chính
            Double shippingPercentage = totalExpenses.compareTo(BigDecimal.ZERO) > 0
                ? shippingExpenses.divide(totalExpenses, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue()
                : 0.0;
            Double packagingPercentage = totalExpenses.compareTo(BigDecimal.ZERO) > 0
                ? packagingExpenses.divide(totalExpenses, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue()
                : 0.0;
            Double processingPercentage = totalExpenses.compareTo(BigDecimal.ZERO) > 0
                ? processingExpenses.divide(totalExpenses, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue()
                : 0.0;
            Double marketingPercentage = totalExpenses.compareTo(BigDecimal.ZERO) > 0
                ? marketingExpenses.divide(totalExpenses, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue()
                : 0.0;
            Double otherPercentage = totalExpenses.compareTo(BigDecimal.ZERO) > 0
                ? otherExpenses.divide(totalExpenses, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue()
                : 0.0;

            return ExpenseStatisticsResponse.builder()
                .fromDate(fromDate)
                .toDate(toDate)
                .totalExpenses(totalExpenses)
                .shippingExpenses(shippingExpenses)
                .packagingExpenses(packagingExpenses)
                .processingExpenses(processingExpenses)
                .marketingExpenses(marketingExpenses)
                .otherExpenses(otherExpenses)
                .shippingPercentage(shippingPercentage)
                .packagingPercentage(packagingPercentage)
                .processingPercentage(processingPercentage)
                .marketingPercentage(marketingPercentage)
                .otherPercentage(otherPercentage)
                .expenseByType(expenseByType)
                .dailyStats(new ArrayList<>()) // Simplified for now
                .build();

        } catch (Exception e) {
            log.error("Error getting expense statistics", e);
            throw new RuntimeException("Lỗi khi lấy thống kê chi phí: " + e.getMessage());
        }
    }
}
