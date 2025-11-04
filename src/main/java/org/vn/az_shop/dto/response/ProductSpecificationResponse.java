package org.vn.az_shop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductSpecificationResponse {
    
    private Long id;
    private String specName;
    private String specValue;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
