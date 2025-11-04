package org.vn.az_shop.dto.request;


import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.vn.az_shop.model.Order;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateOrderRequest {
    
    @NotBlank(message = "Tên khách hàng không được để trống")
    @Size(max = 100, message = "Tên khách hàng không được vượt quá 100 ký tự")
    private String customerName;
    
    @NotBlank(message = "Email khách hàng không được để trống")
    @Email(message = "Email không hợp lệ")
    @Size(max = 100, message = "Email không được vượt quá 100 ký tự")
    private String customerEmail;
    
    @NotBlank(message = "Số điện thoại không được để trống")
    @Size(max = 15, message = "Số điện thoại không được vượt quá 15 ký tự")
    private String customerPhone;
    
    @NotBlank(message = "Địa chỉ giao hàng không được để trống")
    @Size(max = 500, message = "Địa chỉ không được vượt quá 500 ký tự")
    private String customerAddress;
    
    @Size(max = 1000, message = "Ghi chú không được vượt quá 1000 ký tự")
    private String notes;
    
    @Size(max = 500, message = "URL hình ảnh không được vượt quá 500 ký tự")
    private String orderImage;
    
    @Valid
    private List<OrderItemRequest> items;
    
    private Order.PaymentMethod paymentMethod;
    private String shippingMethod;
    private Order.OrderStatus orderStatus;
    
    private String adminNotes; // Ghi chú của admin
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderItemRequest {
        private Long id; // ID của OrderItem (null nếu là item mới)
        private Long productId;
        private Integer quantity;
        private Double customPrice; // Admin có thể override giá
        private String itemNotes;
        private Boolean toDelete; // Đánh dấu item cần xóa
    }
}
