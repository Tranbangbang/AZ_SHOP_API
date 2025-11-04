package org.vn.az_shop.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // Chỉ lưu product_id thay vì relationship để tránh circular dependency
    @Column(name = "product_id", nullable = false)
    private Long productId;
    
    // Snapshot data tại thời điểm order (để không bị ảnh hưởng khi product thay đổi)
    @Column(name = "product_name", nullable = false, length = 500)
    private String productName;
    
    @Column(name = "product_serial_number")
    private String productSerialNumber;
    
    @Column(name = "product_image", length = 500)
    private String productImage;
    
    @Column(name = "product_description", columnDefinition = "TEXT")
    private String productDescription;
    
    // Giá tại thời điểm order
    @Column(name = "unit_price", precision = 15, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "discount_amount", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "discount_percent", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal discountPercent = BigDecimal.ZERO;

    @Column(name = "final_unit_price", precision = 15, scale = 2, nullable = false)
    private BigDecimal finalUnitPrice;
    
    // Số lượng và thành tiền
    @Column(name = "quantity", nullable = false)
    private Integer quantity;
    
    @Column(name = "line_total", precision = 15, scale = 2, nullable = false)
    private BigDecimal lineTotal;
    
    // Audit fields
    @Column(name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at")
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // Helper method để tính line total
    public void calculateLineTotal() {
        if (finalUnitPrice != null && quantity != null) {
            this.lineTotal = finalUnitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }
    
    // Helper method để set snapshot data từ product
    public void setSnapshotFromProduct(Product product) {
        this.productId = product.getId(); // Set product ID
        this.productName = product.getName();
        this.productSerialNumber = product.getSerialNumber();
        this.productDescription = product.getDescription();
        this.unitPrice = product.getSellingPrice();
        this.discountAmount = product.getDiscountAmount();
        this.discountPercent = product.getDiscountPercent();

        // Tính final price từ discount amount
        this.finalUnitPrice = product.getFinalPrice();

        // Set ảnh chính
        if (product.getImages() != null && !product.getImages().isEmpty()) {
            this.productImage = product.getImages().get(0);
        }

        // Tính line total
        calculateLineTotal();
    }
}
