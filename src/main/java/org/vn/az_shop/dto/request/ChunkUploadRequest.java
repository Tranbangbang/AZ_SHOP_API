package org.vn.az_shop.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChunkUploadRequest {
    
    @NotBlank(message = "Upload ID không được để trống")
    private String uploadId;
    
    @NotNull(message = "Chunk index không được để trống")
    @Min(value = 0, message = "Chunk index phải >= 0")
    private Integer chunkIndex;
    
    @NotNull(message = "Total chunks không được để trống")
    @Min(value = 1, message = "Total chunks phải >= 1")
    private Integer totalChunks;
    
    @NotBlank(message = "Tên file không được để trống")
    private String fileName;
    
    @NotNull(message = "Kích thước file không được để trống")
    @Min(value = 1, message = "Kích thước file phải > 0")
    private Long fileSize;
    
    @NotBlank(message = "File hash không được để trống")
    private String fileHash; // MD5 hash của toàn bộ file để verify
    
    private String folder; // Thư mục lưu file (videos, documents, etc.)
}
