package org.vn.az_shop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChunkUploadResponse {
    
    private String uploadId;
    private Integer chunkIndex;
    private Integer totalChunks;
    private Boolean chunkUploaded;
    private Boolean uploadCompleted;
    private String fileName;
    private String fileUrl; // Chỉ có khi upload completed
    private Long fileSize;
    private String message;
    private Boolean success;
    
    // Thông tin về các chunk đã upload
    private List<Integer> uploadedChunks;
    private List<Integer> missingChunks;
    private Double progressPercent;
}
