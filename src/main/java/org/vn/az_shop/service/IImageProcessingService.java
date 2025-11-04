package org.vn.az_shop.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface IImageProcessingService {
    
    /**
     * Kiểm tra file có phải là ảnh không
     */
    boolean isImageFile(MultipartFile file);
    
    /**
     * Kiểm tra file có phải là RAW format không
     */
    boolean isRawFormat(String fileName);
    
    /**
     * Convert và nén ảnh sang JPEG (fallback từ WebP)
     * @param file File gốc
     * @param quality Chất lượng (0.1 - 1.0)
     * @param maxWidth Chiều rộng tối đa
     * @param maxHeight Chiều cao tối đa
     * @return byte[] của ảnh JPEG đã nén
     */
    byte[] convertToWebP(MultipartFile file, float quality, int maxWidth, int maxHeight) throws IOException;
    
    /**
     * Resize ảnh với kích thước tối đa
     */
    byte[] resizeImage(MultipartFile file, int maxWidth, int maxHeight, float quality) throws IOException;
    
    /**
     * Tạo thumbnail
     */
    byte[] createThumbnail(MultipartFile file, int width, int height) throws IOException;
    
    /**
     * Lấy thông tin ảnh (width, height, format)
     */
    ImageInfo getImageInfo(MultipartFile file) throws IOException;
    
    /**
     * Class chứa thông tin ảnh
     */
    class ImageInfo {
        private int width;
        private int height;
        private String format;
        private long fileSize;
        
        public ImageInfo(int width, int height, String format, long fileSize) {
            this.width = width;
            this.height = height;
            this.format = format;
            this.fileSize = fileSize;
        }
        
        // Getters
        public int getWidth() { return width; }
        public int getHeight() { return height; }
        public String getFormat() { return format; }
        public long getFileSize() { return fileSize; }
    }
}
