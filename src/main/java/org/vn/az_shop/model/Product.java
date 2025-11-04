package org.vn.az_shop.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 500)
    private String name;
    
    @Column(name = "serial_number", unique = true, nullable = false, length = 100)
    private String serialNumber;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ProductStatus status = ProductStatus.ACTIVE;
    
    @Column(name = "cost_price", precision = 15, scale = 2)
    private BigDecimal costPrice;
    
    @Column(name = "selling_price", precision = 15, scale = 2, nullable = false)
    private BigDecimal sellingPrice;

    @Column(name = "discount_amount", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "discount_percent", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal discountPercent = BigDecimal.ZERO;
    
    // Lưu danh sách ảnh dưới dạng JSON
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "images", columnDefinition = "JSON")
    private List<String> images;
    
    // Lưu danh sách video dưới dạng JSON
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "videos", columnDefinition = "JSON")
    private List<String> videos;
    
    @Column(name = "view_count")
    @Builder.Default
    private Long viewCount = 0L;
    
    @Column(name = "is_featured")
    @Builder.Default
    private Boolean isFeatured = false;

    @Column(name = "current_condition", length = 500)
    private String currentCondition;

    // Fixed product attributes
    @Column(name = "screen_size")
    private String screenSize;

    @Column(name = "case_material")
    private String caseMaterial;

    @Column(name = "color")
    private String color;

    @Column(name = "version")
    private String version;

    @Column(name = "model_v1")
    private String modelV1;

    // Thông số kỹ thuật sản phẩm (linh hoạt)
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ProductSpecification> specifications = new ArrayList<>();

    @Column(name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at")
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    

    
    // Relationship với ProductAttribute
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    @JsonIgnore
    private List<ProductAttribute> attributes;
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // Enum cho trạng thái sản phẩm
    public enum ProductStatus {
        ACTIVE("Đang bán"),
        INACTIVE("Ngừng bán"),
        DRAFT("Bản nháp"),
        OUT_OF_STOCK("Hết hàng"),
        DELETED("Đã xóa");

        
        private final String displayName;
        
        ProductStatus(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    // Helper methods
    public BigDecimal getFinalPrice() {
        if (discountAmount != null && discountAmount.compareTo(BigDecimal.ZERO) > 0) {
            return sellingPrice.subtract(discountAmount);
        }
        return sellingPrice;
    }

    // Method để tính và set discount percent từ discount amount
    public void calculateDiscountPercent() {
        if (sellingPrice != null && sellingPrice.compareTo(BigDecimal.ZERO) > 0 &&
            discountAmount != null && discountAmount.compareTo(BigDecimal.ZERO) > 0) {

            // Tính % giảm giá
            BigDecimal percent = discountAmount
                .multiply(BigDecimal.valueOf(100))
                .divide(sellingPrice, 1, java.math.RoundingMode.HALF_UP); // Làm tròn 1 chữ số thập phân

            // Làm tròn theo logic: 4.1-4.5 → 4, 4.6-4.9 → 5
            this.discountPercent = percent.setScale(0, java.math.RoundingMode.HALF_UP);
        } else {
            this.discountPercent = BigDecimal.ZERO;
        }
    }

    // Method để set discount amount và tự động tính percent
    public void setDiscountAmountAndCalculatePercent(BigDecimal discountAmount) {
        this.discountAmount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        calculateDiscountPercent();
    }
    
    public BigDecimal getProfit() {
        if (costPrice != null) {
            return getFinalPrice().subtract(costPrice);
        }
        return BigDecimal.ZERO;
    }
    
    public BigDecimal getProfitPercent() {
        if (costPrice != null && costPrice.compareTo(BigDecimal.ZERO) > 0) {
            return getProfit().multiply(BigDecimal.valueOf(100)).divide(costPrice, 2, BigDecimal.ROUND_HALF_UP);
        }
        return BigDecimal.ZERO;
    }
}
