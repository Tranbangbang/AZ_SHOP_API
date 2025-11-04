package org.vn.az_shop.service;

import org.springframework.web.multipart.MultipartFile;
import org.vn.az_shop.dto.response.FileUploadResponse;

import java.util.List;

public interface IFileUploadService {
    
    /**
     * Upload single file
     */
    FileUploadResponse uploadFile(MultipartFile file, String folder);

    /**
     * Upload single file with image processing
     */
    FileUploadResponse uploadFileWithProcessing(MultipartFile file, String folder, boolean autoCompress);
    
    /**
     * Upload multiple files
     */
    List<FileUploadResponse> uploadFiles(List<MultipartFile> files, String folder);
    
    /**
     * Delete file
     */
    boolean deleteFile(String fileName, String folder);
    
    /**
     * Check if file exists
     */
    boolean fileExists(String fileName, String folder);
    
    /**
     * Get file URL
     */
    String getFileUrl(String fileName, String folder);
    
    /**
     * Validate file
     */
    void validateFile(MultipartFile file);
}
