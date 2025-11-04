package org.vn.az_shop.dto.request;

import com.alibaba.excel.annotation.ExcelProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.vn.az_shop.converter.ProductStatusConverter;
import org.vn.az_shop.model.Product;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateProductRequest {
    
    @NotBlank(message = "Tên sản phẩm không được để trống")
    @Size(max = 500, message = "Tên sản phẩm không được vượt quá 500 ký tự")
    private String name;
    
    @NotBlank(message = "Số seri không được để trống")
    @Size(max = 100, message = "Số seri không được vượt quá 100 ký tự")
    private String serialNumber;
    
    @Size(max = 5000, message = "Mô tả không được vượt quá 5000 ký tự")
    private String description;
    
    @NotNull(message = "Danh mục không được để trống")
    private Long categoryId;
    
    @NotNull(message = "Thương hiệu không được để trống")
    private Long brandId;
    
    @Builder.Default
    //@ExcelProperty(value = "status", converter = ProductStatusConverter.class)
    //@ExcelProperty("status")
    //private String status;
    private Product.ProductStatus status = Product.ProductStatus.ACTIVE;
    
    @DecimalMin(value = "0.0", inclusive = false, message = "Giá nhập phải lớn hơn 0")
    private BigDecimal costPrice;
    
    @NotNull(message = "Giá bán không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Giá bán phải lớn hơn 0")
    private BigDecimal sellingPrice;

    @DecimalMin(value = "0.0", message = "Số tiền giảm giá không được âm")
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;
    
    private List<String> images;
    
    private List<String> videos;
    
    @Builder.Default
    private Boolean isFeatured = false;

    @Size(max = 500, message = "Tình trạng hiện tại không được vượt quá 500 ký tự")
    private String currentCondition;

    // Fixed product attributes
    @Size(max = 255, message = "Kích thước màn hình không được vượt quá 255 ký tự")
    private String screenSize;

    @Size(max = 255, message = "Chất liệu vỏ không được vượt quá 255 ký tự")
    private String caseMaterial;

    @Size(max = 255, message = "Màu sắc không được vượt quá 255 ký tự")
    private String color;

    @Size(max = 255, message = "Phiên bản không được vượt quá 255 ký tự")
    private String version;

    @Size(max = 255, message = "Model V1 không được vượt quá 255 ký tự")
    private String modelV1;

    // Thông số kỹ thuật sản phẩm (linh hoạt)
    @Valid
    private List<ProductSpecificationRequest> specifications;

    @Valid
    private List<ProductAttributeRequest> attributes;
}
