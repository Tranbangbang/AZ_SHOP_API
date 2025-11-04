package org.vn.az_shop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.vn.az_shop.model.Product;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {
    
    private Long id;
    private String name;
    private String serialNumber;
    private String description;
    private Product.ProductStatus status;
    private String statusDisplayName;
    private BigDecimal costPrice;
    private BigDecimal sellingPrice;
    private BigDecimal discountAmount;
    private BigDecimal discountPercent;
    private BigDecimal finalPrice;
    private BigDecimal profit;
    private BigDecimal profitPercent;
    private List<String> images;
    private List<String> videos;
    private Long viewCount;
    private Boolean isFeatured;
    private String currentCondition;

    // Fixed product attributes
    private String screenSize;
    private String caseMaterial;
    private String color;
    private String version;
    private String modelV1;

    // Thông số kỹ thuật sản phẩm (linh hoạt)
    private List<ProductSpecificationResponse> specifications;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
    
    // Category info
    private Long categoryId;
    private String categoryName;
    private String categoryDescription;
    private String categorySlug;
    
    // Brand info
    private Long brandId;
    private String brandName;
    private String brandSlug;
    private String brandLogoUrl;
    
    // Attributes
    private List<ProductAttributeResponse> attributes;
}
