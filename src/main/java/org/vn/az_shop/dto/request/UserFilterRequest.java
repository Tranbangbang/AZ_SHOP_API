package org.vn.az_shop.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserFilterRequest {
    
    // Tìm kiếm theo keyword (username, email, fullName)
    private String keyword;
    
    // Lọc theo trạng thái active
    private Boolean isActive;
    
    // Lọc theo roles
    private List<String> roles;
    
    // Lọc theo thời gian tạo
    private LocalDateTime createdFrom;
    private LocalDateTime createdTo;
    
    // Lọc theo thời gian cập nhật
    private LocalDateTime updatedFrom;
    private LocalDateTime updatedTo;
    
    // Sắp xếp
    private String sortBy = "id"; // id, username, email, createdAt, updatedAt
    private String sortDirection = "desc"; // asc, desc
    
    // Phân trang
    private Integer page = 0;
    private Integer size = 10;
}
