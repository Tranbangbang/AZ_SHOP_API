package org.vn.az_shop.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "order_status_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderStatusHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @Column(name = "old_status")
    private String oldStatus;
    
    @Column(name = "new_status", nullable = false)
    private String newStatus;
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "changed_by")
    private String changedBy; // Admin username hoặc 'CUSTOMER' hoặc 'SYSTEM'
    
    @Column(name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    // Helper method để tạo history entry
    public static OrderStatusHistory create(Order order, String oldStatus, String newStatus, String notes, String changedBy) {
        return OrderStatusHistory.builder()
            .order(order)
            .oldStatus(oldStatus)
            .newStatus(newStatus)
            .notes(notes)
            .changedBy(changedBy)
            .build();
    }
}
