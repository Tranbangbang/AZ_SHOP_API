package org.vn.az_shop.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateBannerRequest {
    
    @NotBlank(message = "Tiêu đề không được để trống")
    @Size(max = 255, message = "Tiêu đề không được quá 255 ký tự")
    private String title;
    
    @Size(max = 500, message = "Mô tả không được quá 500 ký tự")
    private String description;
    
    @NotBlank(message = "URL hình ảnh không được để trống")
    @Size(max = 500, message = "URL hình ảnh không được quá 500 ký tự")
    private String imageUrl;
    
    @Size(max = 500, message = "URL liên kết không được quá 500 ký tự")
    private String linkUrl;
    
    @NotNull(message = "Vị trí hiển thị không được để trống")
    private Integer position; // 1: header, 2: sidebar, 3: footer, 4: home-slider, etc.
    
    private Integer sortOrder = 0;
    
    private Boolean isActive = true;
    
    private LocalDateTime startDate;
    
    private LocalDateTime endDate;
}
