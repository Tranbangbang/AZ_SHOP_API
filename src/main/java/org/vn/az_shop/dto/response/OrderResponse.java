package org.vn.az_shop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.vn.az_shop.model.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {
    
    private Long id;
    private String orderNumber;
    private Order.OrderStatus orderStatus;
    private String orderStatusDisplayName;
    
    // Thông tin khách hàng
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String customerAddress;
    private String notes;
    private String orderImage;

    // Thông tin tiền
    private BigDecimal subtotal;
    private BigDecimal shippingFee;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    
    // Thanh toán & giao hàng
    private Order.PaymentMethod paymentMethod;
    private String paymentMethodDisplayName;
    private Order.PaymentStatus paymentStatus;
    private String paymentStatusDisplayName;
    private String shippingMethod;
    
    // Ngày tháng
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime estimatedDeliveryDate;
    private LocalDateTime actualDeliveryDate;
    
    // Items
    private List<OrderItemResponse> items;
    
    // Status history
    private List<OrderStatusHistoryResponse> statusHistory;
    
    // Computed fields
    private Integer totalItems;
    private Integer totalQuantity;
    private Boolean canCancel; // Có thể cancel không
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderItemResponse {
        private Long id;
        private Long productId;
        private String productName;
        private String productSerialNumber;
        private String productImage;
        private String productDescription;
        
        private BigDecimal unitPrice;
        private BigDecimal discountAmount;
        private BigDecimal discountPercent;
        private BigDecimal finalUnitPrice;
        private Integer quantity;
        private BigDecimal lineTotal;
        
        private LocalDateTime createdAt;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderStatusHistoryResponse {
        private Long id;
        private String oldStatus;
        private String newStatus;
        private String notes;
        private String changedBy;
        private LocalDateTime createdAt;
    }
}
