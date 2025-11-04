package org.vn.az_shop.service;

import org.springframework.web.multipart.MultipartFile;
import org.vn.az_shop.dto.request.ChunkUploadRequest;
import org.vn.az_shop.dto.response.ChunkUploadResponse;

import java.util.List;

public interface IChunkedUploadService {
    
    /**
     * Khởi tạo upload session
     */
    ChunkUploadResponse initializeUpload(String fileName, Long fileSize, String fileHash, 
                                       Integer totalChunks, String folder, Long userId);
    
    /**
     * Upload một chunk
     */
    ChunkUploadResponse uploadChunk(String uploadId, Integer chunkIndex, MultipartFile chunkFile);
    
    /**
     * Hoàn thành upload (merge chunks)
     */
    ChunkUploadResponse completeUpload(String uploadId);
    
    /**
     * Hủy upload
     */
    void cancelUpload(String uploadId);
    
    /**
     * Lấy trạng thái upload
     */
    ChunkUploadResponse getUploadStatus(String uploadId);
    
    /**
     * Lấy danh sách upload của user
     */
    List<ChunkUploadResponse> getUserUploads(Long userId);
    
    /**
     * Dọn dẹp upload sessions hết hạn
     */
    void cleanupExpiredSessions();
    
    /**
     * Kiểm tra file đã tồn tại (duplicate check)
     */
    ChunkUploadResponse checkFileExists(String fileHash);
}
