package org.vn.az_shop.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "banners")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Banner {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    
    @Size(max = 255)
    @Column(name = "title", nullable = false)
    private String title;
    
    @Size(max = 500)
    @Column(name = "description")
    private String description;
    
    @Size(max = 500)
    @Column(name = "image_url", nullable = false)
    private String imageUrl;
    
    @Size(max = 500)
    @Column(name = "link_url")
    private String linkUrl;
    
    @Column(name = "position")
    private Integer position; // Vị trí hiển thị (1: header, 2: sidebar, 3: footer, etc.)
    
    @Column(name = "sort_order")
    private Integer sortOrder; // Thứ tự sắp xếp
    
    @Column(name = "is_active")
    private Boolean isActive;
    
    @Column(name = "start_date")
    private LocalDateTime startDate;
    
    @Column(name = "end_date")
    private LocalDateTime endDate;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isActive == null) {
            isActive = true;
        }
        if (sortOrder == null) {
            sortOrder = 0;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
