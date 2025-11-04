package org.vn.az_shop.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductAttributeRequest {
    
    @NotBlank(message = "Tên thuộc tính không được để trống")
    private String name;
    
    @NotBlank(message = "Giá trị thuộc tính không được để trống")
    private String value;
    
    private Integer sortOrder;
}
