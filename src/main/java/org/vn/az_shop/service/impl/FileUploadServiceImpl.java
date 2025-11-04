package org.vn.az_shop.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.vn.az_shop.dto.response.FileUploadResponse;
import org.vn.az_shop.service.IFileUploadService;
import org.vn.az_shop.service.IImageProcessingService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class FileUploadServiceImpl implements IFileUploadService {

    @Value("${file.upload.dir}")
    private String uploadDir;

    @Value("${file.base-url}")
    private String baseUrl;

    @Value("${file.upload.allowed-types}")
    private String allowedTypes;

    @Value("${file.upload.max-size}")
    private String maxSizeStr;

    @Autowired
    private IImageProcessingService imageProcessingService;

    @Override
    public FileUploadResponse uploadFile(MultipartFile file, String folder) {
        return uploadFileWithProcessing(file, folder, false);
    }

    @Override
    public FileUploadResponse uploadFileWithProcessing(MultipartFile file, String folder, boolean autoCompress) {
        try {
            log.info("Uploading file: {} to folder: {}, autoCompress: {}",
                    file.getOriginalFilename(), folder, autoCompress);

            // Validate file
            validateFile(file);

            // Create upload directory if not exists
            Path uploadPath = createUploadDirectory(folder);

            // Process RAW image formats only
            MultipartFile processedFile = file;
            String finalFileName = generateUniqueFileName(file.getOriginalFilename());

            // Chỉ convert RAW formats, file ảnh thường giữ nguyên
            if (imageProcessingService.isRawFormat(file.getOriginalFilename())) {
                log.info("Detected RAW format, converting: {}", file.getOriginalFilename());
                processedFile = processRawImageFile(file, finalFileName);
                if (processedFile != null) {
                    // Đổi extension thành .jpg cho RAW files
                    finalFileName = changeFileExtension(finalFileName, "jpg");
                }
            } else {
                log.info("Regular image format, uploading as-is: {}", file.getOriginalFilename());
            }

            // Save file
            Path filePath = uploadPath.resolve(finalFileName);
            Files.copy(processedFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Generate file URL
            String fileUrl = getFileUrl(finalFileName, folder);

            log.info("File uploaded successfully: {} (original: {})",
                    finalFileName, file.getOriginalFilename());

            return FileUploadResponse.builder()
                    .fileName(finalFileName)
                    .originalFileName(file.getOriginalFilename())
                    .fileUrl(fileUrl)
                    .fileType(processedFile.getContentType())
                    .fileSize(processedFile.getSize())
                    .folder(folder)
                    .success(true)
                    .message("Upload thành công" + (autoCompress && imageProcessingService.isImageFile(file) ? " (đã nén)" : ""))
                    .build();

        } catch (Exception e) {
            log.error("Error uploading file: {}", file.getOriginalFilename(), e);
            return FileUploadResponse.builder()
                    .originalFileName(file.getOriginalFilename())
                    .success(false)
                    .message("Upload thất bại: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public List<FileUploadResponse> uploadFiles(List<MultipartFile> files, String folder) {
        List<FileUploadResponse> responses = new ArrayList<>();

        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                FileUploadResponse response = uploadFile(file, folder);
                responses.add(response);
            } else {
                responses.add(FileUploadResponse.builder()
                        .success(false)
                        .message("File rỗng")
                        .build());
            }
        }

        return responses;
    }

    @Override
    public boolean deleteFile(String fileName, String folder) {
        try {
            Path filePath = Paths.get(uploadDir, folder, fileName);
            boolean deleted = Files.deleteIfExists(filePath);
            
            if (deleted) {
                log.info("File deleted successfully: {}", fileName);
            } else {
                log.warn("File not found for deletion: {}", fileName);
            }
            
            return deleted;
        } catch (IOException e) {
            log.error("Error deleting file: {}", fileName, e);
            return false;
        }
    }

    @Override
    public boolean fileExists(String fileName, String folder) {
        Path filePath = Paths.get(uploadDir, folder, fileName);
        return Files.exists(filePath);
    }

    @Override
    public String getFileUrl(String fileName, String folder) {
        return baseUrl + "/" + folder + "/" + fileName;
    }

    @Override
    public void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File không được để trống");
        }

        // Check file size
        long maxSize = parseMaxSize(maxSizeStr);
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("File quá lớn. Kích thước tối đa: " + maxSizeStr);
        }

        // Check file type
        String fileExtension = getFileExtension(file.getOriginalFilename());
        if (!isAllowedFileType(fileExtension)) {
            throw new IllegalArgumentException("Loại file không được hỗ trợ. Chỉ chấp nhận: " + allowedTypes);
        }

        // Check filename
        String fileName = StringUtils.cleanPath(file.getOriginalFilename());
        if (fileName.contains("..")) {
            throw new IllegalArgumentException("Tên file không hợp lệ: " + fileName);
        }
    }

    private Path createUploadDirectory(String folder) throws IOException {
        Path uploadPath = Paths.get(uploadDir, folder);
        
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
            log.info("Created upload directory: {}", uploadPath);
        }
        
        return uploadPath;
    }

    private String generateUniqueFileName(String originalFileName) {
        String fileExtension = getFileExtension(originalFileName);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        
        return timestamp + "_" + uuid + "." + fileExtension;
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        
        return fileName.substring(lastDotIndex + 1).toLowerCase();
    }

    private boolean isAllowedFileType(String fileExtension) {
        if (allowedTypes == null || allowedTypes.isEmpty()) {
            return true;
        }
        
        List<String> allowedList = Arrays.asList(allowedTypes.toLowerCase().split(","));
        return allowedList.contains(fileExtension.toLowerCase());
    }

    private long parseMaxSize(String maxSizeStr) {
        if (maxSizeStr == null || maxSizeStr.isEmpty()) {
            return 50 * 1024 * 1024; // Default 10MB
        }
        
        String sizeStr = maxSizeStr.toLowerCase().trim();
        long multiplier = 1;
        
        if (sizeStr.endsWith("kb")) {
            multiplier = 1024;
            sizeStr = sizeStr.substring(0, sizeStr.length() - 2);
        } else if (sizeStr.endsWith("mb")) {
            multiplier = 1024 * 1024;
            sizeStr = sizeStr.substring(0, sizeStr.length() - 2);
        } else if (sizeStr.endsWith("gb")) {
            multiplier = 1024 * 1024 * 1024;
            sizeStr = sizeStr.substring(0, sizeStr.length() - 2);
        }
        
        try {
            return Long.parseLong(sizeStr.trim()) * multiplier;
        } catch (NumberFormatException e) {
            log.warn("Invalid max size format: {}, using default 10MB", maxSizeStr);
            return 50 * 1024 * 1024;
        }
    }

    /**
     * Process RAW image file (convert to JPEG)
     */
    private MultipartFile processRawImageFile(MultipartFile originalFile, String fileName) {
        try {
            // Convert RAW format to JPEG with compression
            log.info("Converting RAW format to JPEG: {}", originalFile.getOriginalFilename());
            byte[] processedBytes = imageProcessingService.convertToWebP(originalFile, 0.8f, 1920, 1080);

            // Create new MultipartFile from processed bytes
            return new ProcessedMultipartFile(
                    processedBytes,
                    fileName,
                    originalFile.getOriginalFilename(),
                    "image/jpeg"
            );

        } catch (Exception e) {
            log.error("Error processing RAW image: {}", originalFile.getOriginalFilename(), e);
            return originalFile; // Return original if processing fails
        }
    }

    /**
     * Change file extension
     */
    private String changeFileExtension(String fileName, String newExtension) {
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return fileName + "." + newExtension;
        }
        return fileName.substring(0, lastDotIndex + 1) + newExtension;
    }

    /**
     * Custom MultipartFile implementation for processed images
     */
    private static class ProcessedMultipartFile implements MultipartFile {
        private final byte[] content;
        private final String name;
        private final String originalFilename;
        private final String contentType;

        public ProcessedMultipartFile(byte[] content, String name, String originalFilename, String contentType) {
            this.content = content;
            this.name = name;
            this.originalFilename = originalFilename;
            this.contentType = contentType;
        }

        @Override
        public String getName() { return name; }

        @Override
        public String getOriginalFilename() { return originalFilename; }

        @Override
        public String getContentType() { return contentType; }

        @Override
        public boolean isEmpty() { return content.length == 0; }

        @Override
        public long getSize() { return content.length; }

        @Override
        public byte[] getBytes() { return content; }

        @Override
        public java.io.InputStream getInputStream() {
            return new java.io.ByteArrayInputStream(content);
        }

        @Override
        public void transferTo(java.io.File dest) throws IOException {
            java.nio.file.Files.write(dest.toPath(), content);
        }
    }
}
