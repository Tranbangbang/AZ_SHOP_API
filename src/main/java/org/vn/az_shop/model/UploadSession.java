package org.vn.az_shop.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "upload_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UploadSession {
    
    @Id
    private String uploadId; // UUID
    
    @Column(name = "file_name", nullable = false)
    private String fileName;
    
    @Column(name = "file_size", nullable = false)
    private Long fileSize;
    
    @Column(name = "file_hash", nullable = false)
    private String fileHash; // MD5 hash để verify
    
    @Column(name = "total_chunks", nullable = false)
    private Integer totalChunks;
    
    @Column(name = "uploaded_chunks", columnDefinition = "TEXT")
    private String uploadedChunks; // JSON array của các chunk đã upload
    
    @Column(name = "folder")
    private String folder;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private UploadStatus status = UploadStatus.IN_PROGRESS;
    
    @Column(name = "final_file_path")
    private String finalFilePath; // Đường dẫn file sau khi merge
    
    @Column(name = "final_file_url")
    private String finalFileUrl; // URL truy cập file
    
    @Column(name = "temp_dir")
    private String tempDir; // Thư mục tạm chứa chunks
    
    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt; // Session hết hạn sau 24h
    

    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // Enum cho trạng thái upload
    public enum UploadStatus {
        IN_PROGRESS("Đang upload"),
        COMPLETED("Hoàn thành"),
        FAILED("Thất bại"),
        EXPIRED("Hết hạn"),
        CANCELLED("Đã hủy");
        
        private final String displayName;
        
        UploadStatus(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
}
