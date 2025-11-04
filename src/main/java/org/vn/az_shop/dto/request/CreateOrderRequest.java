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
public class CreateOrderRequest {
    
    // Thông tin khách hàng
    @NotBlank(message = "Họ tên không được để trống")
    @Size(min = 2, max = 255, message = "Họ tên phải từ 2-255 ký tự")
    private String customerName;
    
    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    private String customerEmail;
    
    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^[0-9]{10,11}$", message = "Số điện thoại phải có 10-11 chữ số")
    private String customerPhone;
    
    @NotBlank(message = "Địa chỉ không được để trống")
    @Size(min = 10, max = 1000, message = "Địa chỉ phải từ 10-1000 ký tự")
    private String customerAddress;
    
    @Size(max = 1000, message = "Ghi chú không được quá 1000 ký tự")
    private String notes;

    @Size(max = 500, message = "URL hình ảnh không được vượt quá 500 ký tự")
    private String orderImage;

    // Thông tin đơn hàng
    @NotEmpty(message = "Đơn hàng phải có ít nhất 1 sản phẩm")
    @Valid
    private List<CreateOrderItemRequest> items;
    
    @NotNull(message = "Phương thức thanh toán không được để trống")
    private Order.PaymentMethod paymentMethod;
    
    private String shippingMethod;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateOrderItemRequest {

        @NotNull(message = "ID sản phẩm không được để trống")
        @Positive(message = "ID sản phẩm phải là số dương")
        private Long productId;

        @NotNull(message = "Số lượng không được để trống")
        @Min(value = 1, message = "Số lượng phải ít nhất là 1")
        @Max(value = 999, message = "Số lượng không được quá 999")
        private Integer quantity;
    }
}
