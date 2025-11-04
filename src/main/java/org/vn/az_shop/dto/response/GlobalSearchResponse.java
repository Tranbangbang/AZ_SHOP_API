package org.vn.az_shop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GlobalSearchResponse {
    
    private String query;                    // Từ khóa tìm kiếm
    private Integer totalResults;            // Tổng số kết quả
    private Long searchTime;                 // Thời gian tìm kiếm (ms)
    
    // Kết quả theo từng loại
    private List<ProductSearchResult> products;
    private List<OrderSearchResult> orders;
    private List<ExpenseSearchResult> expenses;
    private List<CategorySearchResult> categories;
    private List<BrandSearchResult> brands;
    private List<CustomerSearchResult> customers;
    private List<UserSearchResult> users;
    
    // Thống kê kết quả
    private SearchStatistics statistics;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProductSearchResult {
        private Long id;
        private String name;
        private String serialNumber;
        private String description;
        private String categoryName;
        private String brandName;
        private String status;
        private BigDecimal sellingPrice;
        private String matchField;              // Trường được match (name, serialNumber, description)
        private String highlightedText;         // Text được highlight
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderSearchResult {
        private Long id;
        private String orderNumber;
        private String customerName;
        private String customerEmail;
        private String customerPhone;
        private String status;
        private BigDecimal totalAmount;
        private LocalDateTime createdAt;
        private String matchField;              // Trường được match
        private String highlightedText;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ExpenseSearchResult {
        private Long id;
        private String expenseName;
        private String expenseType;
        private String description;
        private BigDecimal amount;
        private LocalDateTime createdAt;
        private String matchField;
        private String highlightedText;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CategorySearchResult {
        private Long id;
        private String name;
        private String description;
        private Boolean isActive;
        private Integer productCount;
        private String matchField;
        private String highlightedText;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BrandSearchResult {
        private Long id;
        private String name;
        private String description;
        private Boolean isActive;
        private Integer productCount;
        private String matchField;
        private String highlightedText;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CustomerSearchResult {
        private String name;
        private String email;
        private String phone;
        private Integer orderCount;
        private BigDecimal totalSpent;
        private LocalDateTime lastOrderDate;
        private String matchField;
        private String highlightedText;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserSearchResult {
        private Long id;
        private String username;
        private String email;
        private String fullName;
        private Boolean isActive;
        private String roles;
        private LocalDateTime createdAt;
        private String matchField;
        private String highlightedText;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SearchStatistics {
        private Integer productCount;
        private Integer orderCount;
        private Integer expenseCount;
        private Integer categoryCount;
        private Integer brandCount;
        private Integer customerCount;
        private Integer userCount;
    }
}
