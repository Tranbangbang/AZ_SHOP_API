package org.vn.az_shop.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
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
public class AdminCreateOrderRequest {
    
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
    
    @NotEmpty(message = "Danh sách sản phẩm không được để trống")
    @Valid
    private List<AdminOrderItemRequest> items;
    
    @Builder.Default
    private Order.PaymentMethod paymentMethod = Order.PaymentMethod.COD;
    
    @Builder.Default
    private String  shippingMethod = "STANDARD";
    
    @Builder.Default
    private Order.OrderStatus orderStatus = Order.OrderStatus.PENDING;
    
    // Admin có thể set trạng thái ban đầu
    private String adminNotes; // Ghi chú của admin
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AdminOrderItemRequest {

        @NotNull(message = "ID sản phẩm không được để trống")
        @Positive(message = "ID sản phẩm phải là số dương")
        private Long productId;

        @NotNull(message = "Số lượng không được để trống")
        @Min(value = 1, message = "Số lượng phải ít nhất là 1")
        @Max(value = 999, message = "Số lượng không được quá 999")
        private Integer quantity;

    }
}
