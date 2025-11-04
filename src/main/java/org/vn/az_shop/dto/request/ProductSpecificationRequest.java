package org.vn.az_shop.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductSpecificationRequest {
    
    @NotBlank(message = "Tên thông số không được để trống")
    @Size(max = 255, message = "Tên thông số không được vượt quá 255 ký tự")
    private String specName;
    
    @NotBlank(message = "Giá trị thông số không được để trống")
    @Size(max = 1000, message = "Giá trị thông số không được vượt quá 1000 ký tự")
    private String specValue;
}
