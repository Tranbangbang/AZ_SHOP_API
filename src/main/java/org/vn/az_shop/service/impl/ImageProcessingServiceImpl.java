package org.vn.az_shop.service.impl;

import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.vn.az_shop.service.IImageProcessingService;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

@Service
@Slf4j
public class ImageProcessingServiceImpl implements IImageProcessingService {

    // Supported image formats
    private static final List<String> IMAGE_FORMATS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "tiff", "tif", "webp"
    );
    
    // RAW formats that need processing
    private static final List<String> RAW_FORMATS = Arrays.asList(
            "raw", "cr2", "nef", "arw", "orf", "rw2", "pef", "raf", "dng", 
            "tiff", "bmp", "tif"
    );

    @Override
    public boolean isImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return false;
        }
        
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            return false;
        }
        
        String extension = getFileExtension(fileName).toLowerCase();
        return IMAGE_FORMATS.contains(extension) || RAW_FORMATS.contains(extension);
    }

    @Override
    public boolean isRawFormat(String fileName) {
        if (fileName == null) {
            return false;
        }
        
        String extension = getFileExtension(fileName).toLowerCase();
        return RAW_FORMATS.contains(extension);
    }

    @Override
    public byte[] convertToWebP(MultipartFile file, float quality, int maxWidth, int maxHeight) throws IOException {
        try {
            log.info("Converting image to JPEG (WebP not supported): {}, quality: {}, maxSize: {}x{}",
                    file.getOriginalFilename(), quality, maxWidth, maxHeight);

            // Read original image
            BufferedImage originalImage = ImageIO.read(file.getInputStream());
            if (originalImage == null) {
                throw new IOException("Cannot read image file: " + file.getOriginalFilename());
            }

            // Calculate new dimensions while maintaining aspect ratio
            int[] newDimensions = calculateNewDimensions(
                    originalImage.getWidth(),
                    originalImage.getHeight(),
                    maxWidth,
                    maxHeight
            );

            // Create JPEG image with compression (fallback from WebP)
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            Thumbnails.of(originalImage)
                    .size(newDimensions[0], newDimensions[1])
                    .outputQuality(quality)
                    .outputFormat("jpg")
                    .toOutputStream(outputStream);

            byte[] jpegBytes = outputStream.toByteArray();

            log.info("Image converted successfully. Original: {}KB, JPEG: {}KB, Compression: {:.1f}%",
                    file.getSize() / 1024,
                    jpegBytes.length / 1024,
                    (1.0 - (double) jpegBytes.length / file.getSize()) * 100);

            return jpegBytes;

        } catch (Exception e) {
            log.error("Error converting image: {}", file.getOriginalFilename(), e);
            throw new IOException("Failed to convert image: " + e.getMessage());
        }
    }

    @Override
    public byte[] resizeImage(MultipartFile file, int maxWidth, int maxHeight, float quality) throws IOException {
        try {
            log.info("Resizing image: {}, maxSize: {}x{}, quality: {}", 
                    file.getOriginalFilename(), maxWidth, maxHeight, quality);

            BufferedImage originalImage = ImageIO.read(file.getInputStream());
            if (originalImage == null) {
                throw new IOException("Cannot read image file: " + file.getOriginalFilename());
            }

            int[] newDimensions = calculateNewDimensions(
                    originalImage.getWidth(), 
                    originalImage.getHeight(), 
                    maxWidth, 
                    maxHeight
            );

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            String outputFormat = getFileExtension(file.getOriginalFilename()).toLowerCase();
            
            // Use JPEG for better compression if original is not PNG/GIF
            if (!Arrays.asList("png", "gif").contains(outputFormat)) {
                outputFormat = "jpg";
            }

            Thumbnails.of(originalImage)
                    .size(newDimensions[0], newDimensions[1])
                    .outputQuality(quality)
                    .outputFormat(outputFormat)
                    .toOutputStream(outputStream);

            return outputStream.toByteArray();

        } catch (Exception e) {
            log.error("Error resizing image: {}", file.getOriginalFilename(), e);
            throw new IOException("Failed to resize image: " + e.getMessage());
        }
    }

    @Override
    public byte[] createThumbnail(MultipartFile file, int width, int height) throws IOException {
        try {
            log.info("Creating thumbnail: {}, size: {}x{}", file.getOriginalFilename(), width, height);

            BufferedImage originalImage = ImageIO.read(file.getInputStream());
            if (originalImage == null) {
                throw new IOException("Cannot read image file: " + file.getOriginalFilename());
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            Thumbnails.of(originalImage)
                    .size(width, height)
                    .outputQuality(0.8f)
                    .outputFormat("jpg")
                    .toOutputStream(outputStream);

            return outputStream.toByteArray();

        } catch (Exception e) {
            log.error("Error creating thumbnail: {}", file.getOriginalFilename(), e);
            throw new IOException("Failed to create thumbnail: " + e.getMessage());
        }
    }

    @Override
    public ImageInfo getImageInfo(MultipartFile file) throws IOException {
        try {
            ImageInputStream iis = ImageIO.createImageInputStream(file.getInputStream());
            Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
            
            if (readers.hasNext()) {
                ImageReader reader = readers.next();
                reader.setInput(iis);
                
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                String format = reader.getFormatName();
                
                reader.dispose();
                iis.close();
                
                return new ImageInfo(width, height, format, file.getSize());
            } else {
                throw new IOException("No suitable ImageReader found for file: " + file.getOriginalFilename());
            }
            
        } catch (Exception e) {
            log.error("Error getting image info: {}", file.getOriginalFilename(), e);
            throw new IOException("Failed to get image info: " + e.getMessage());
        }
    }

    /**
     * Calculate new dimensions while maintaining aspect ratio
     */
    private int[] calculateNewDimensions(int originalWidth, int originalHeight, int maxWidth, int maxHeight) {
        double aspectRatio = (double) originalWidth / originalHeight;
        
        int newWidth = originalWidth;
        int newHeight = originalHeight;
        
        // Scale down if larger than max dimensions
        if (originalWidth > maxWidth || originalHeight > maxHeight) {
            if (aspectRatio > 1) {
                // Landscape
                newWidth = maxWidth;
                newHeight = (int) (maxWidth / aspectRatio);
            } else {
                // Portrait
                newHeight = maxHeight;
                newWidth = (int) (maxHeight * aspectRatio);
            }
        }
        
        return new int[]{newWidth, newHeight};
    }

    /**
     * Get file extension from filename
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        
        return fileName.substring(lastDotIndex + 1);
    }
}
