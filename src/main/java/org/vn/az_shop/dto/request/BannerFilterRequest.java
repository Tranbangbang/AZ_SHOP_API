package org.vn.az_shop.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BannerFilterRequest {
    
    // Tìm kiếm theo keyword (title, description)
    private String keyword;
    
    // Lọc theo trạng thái active
    private Boolean isActive;
    
    // Lọc theo vị trí hiển thị
    private Integer position;
    
    // Lọc theo thời gian tạo
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    
    // Sắp xếp
    private String sortBy = "sortOrder"; // id, title, position, sortOrder, createdAt, updatedAt
    private String sortDirection = "asc"; // asc, desc
    
    // Phân trang
    private Integer page = 0;
    private Integer size = 10;
}
