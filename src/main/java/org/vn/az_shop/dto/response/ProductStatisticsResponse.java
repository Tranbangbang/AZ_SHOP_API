package org.vn.az_shop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductStatisticsResponse {
    
    // Thống kê tổng quan sản phẩm
    private Long totalProducts;              // Tổng số sản phẩm
    private Long totalSoldProducts;          // Tổng số sản phẩm đã bán (có trong order_items)
    private Long totalInventoryProducts;     // Tổng số sản phẩm tồn kho (chưa bán)
    
    // Tỷ lệ phần trăm
    private Double soldPercentage;           // Tỷ lệ bán (%)
    private Double inventoryPercentage;      // Tỷ lệ tồn kho (%)
    
    // Thống kê theo trạng thái
    private Map<String, Long> statusCount;   // Số lượng theo từng trạng thái
    
    // Thống kê theo danh mục
    private Map<String, Long> categoryCount; // Số lượng theo danh mục
    
    // Thống kê theo thương hiệu
    private Map<String, Long> brandCount;    // Số lượng theo thương hiệu
    
    // Top sản phẩm bán chạy
    private java.util.List<TopSellingProduct> topSellingProducts;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TopSellingProduct {
        private Long productId;
        private String productName;
        private String serialNumber;
        private Integer totalQuantitySold;
        private BigDecimal totalRevenue;
        private String categoryName;
        private String brandName;
    }
}
