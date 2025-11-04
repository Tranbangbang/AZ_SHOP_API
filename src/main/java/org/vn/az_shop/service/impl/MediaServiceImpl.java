package org.vn.az_shop.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.vn.az_shop.model.Banner;
import org.vn.az_shop.model.Brand;
import org.vn.az_shop.model.Category;
import org.vn.az_shop.model.Product;
import org.vn.az_shop.repository.IBannerRepository;
import org.vn.az_shop.repository.IBrandRepository;
import org.vn.az_shop.repository.ICategoryRepository;
import org.vn.az_shop.repository.IProductRepository;
import org.vn.az_shop.service.IMediaService;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional(readOnly = true)
public class MediaServiceImpl implements IMediaService {

    @Value("${file.upload.dir}")
    private String uploadDir;

    @Autowired
    private IProductRepository productRepository;

    @Autowired
    private ICategoryRepository categoryRepository;

    @Autowired
    private IBrandRepository brandRepository;

    @Autowired
    private IBannerRepository bannerRepository;

    @Override
    public Map<String, List<String>> getAllImages() {
        Map<String, List<String>> result = new HashMap<>();
        
        try {
            // Lấy ảnh sản phẩm
            List<String> productImages = new ArrayList<>();
            List<Product> products = productRepository.findAll();
            for (Product product : products) {
                if (product.getImages() != null) {
                    productImages.addAll(product.getImages());
                }
            }
            result.put("products", productImages);

            // Lấy ảnh danh mục
            List<String> categoryImages = categoryRepository.findAll().stream()
                    .map(Category::getImageUrl)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            result.put("categories", categoryImages);

            // Lấy logo thương hiệu
            List<String> brandLogos = brandRepository.findAll().stream()
                    .map(Brand::getLogoUrl)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            result.put("brands", brandLogos);

            // Lấy ảnh banner
            List<String> bannerImages = bannerRepository.findAll().stream()
                    .map(Banner::getImageUrl)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            result.put("banners", bannerImages);

        } catch (Exception e) {
            log.error("Error getting all images", e);
        }
        
        return result;
    }

    @Override
    public Map<String, List<String>> getAllVideos() {
        Map<String, List<String>> result = new HashMap<>();
        
        try {
            // Lấy video sản phẩm
            List<String> productVideos = new ArrayList<>();
            List<Product> products = productRepository.findAll();
            for (Product product : products) {
                if (product.getVideos() != null) {
                    productVideos.addAll(product.getVideos());
                }
            }
            result.put("products", productVideos);

            // Lấy video từ thư mục uploads/videos
            List<String> uploadedVideos = getFilesFromDirectory("videos");
            result.put("uploaded", uploadedVideos);

        } catch (Exception e) {
            log.error("Error getting all videos", e);
        }
        
        return result;
    }

    @Override
    public List<String> getAllBannerImages() {
        try {
            return bannerRepository.findAll().stream()
                    .map(Banner::getImageUrl)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error getting banner images", e);
            return new ArrayList<>();
        }
    }

    @Override
    public Map<String, Object> getMediaSummary() {
        Map<String, Object> summary = new HashMap<>();
        
        try {
            // Đếm số lượng ảnh
            Map<String, List<String>> allImages = getAllImages();
            int totalImages = allImages.values().stream()
                    .mapToInt(List::size)
                    .sum();
            summary.put("totalImages", totalImages);
            summary.put("imagesByType", allImages.entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            entry -> entry.getValue().size()
                    )));

            // Đếm số lượng video
            Map<String, List<String>> allVideos = getAllVideos();
            int totalVideos = allVideos.values().stream()
                    .mapToInt(List::size)
                    .sum();
            summary.put("totalVideos", totalVideos);
            summary.put("videosByType", allVideos.entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            entry -> entry.getValue().size()
                    )));

            // Đếm số banner
            int totalBanners = getAllBannerImages().size();
            summary.put("totalBanners", totalBanners);

            // Tính dung lượng thư mục upload
            long totalSize = calculateDirectorySize(uploadDir);
            summary.put("totalSizeBytes", totalSize);
            summary.put("totalSizeMB", totalSize / (1024 * 1024));

        } catch (Exception e) {
            log.error("Error getting media summary", e);
        }
        
        return summary;
    }

    @Override
    @Transactional
    public Map<String, Object> cleanupUnusedMedia() {
        Map<String, Object> result = new HashMap<>();
        int deletedCount = 0;
        
        try {
            // Lấy tất cả file trong thư mục upload
            List<String> allUploadedFiles = getAllUploadedFiles();
            
            // Lấy tất cả file đang được sử dụng
            Set<String> usedFiles = getAllUsedFiles();
            
            // Tìm file không sử dụng
            List<String> unusedFiles = allUploadedFiles.stream()
                    .filter(file -> !usedFiles.contains(file))
                    .collect(Collectors.toList());
            
            // Xóa file không sử dụng
            for (String file : unusedFiles) {
                try {
                    Path filePath = Paths.get(uploadDir, file);
                    if (Files.exists(filePath)) {
                        Files.delete(filePath);
                        deletedCount++;
                        log.info("Deleted unused file: {}", file);
                    }
                } catch (IOException e) {
                    log.error("Error deleting file: {}", file, e);
                }
            }
            
            result.put("deletedCount", deletedCount);
            result.put("deletedFiles", unusedFiles);
            
        } catch (Exception e) {
            log.error("Error cleaning up media", e);
            result.put("error", e.getMessage());
        }
        
        return result;
    }

    private List<String> getFilesFromDirectory(String subDir) {
        List<String> files = new ArrayList<>();
        try {
            Path dirPath = Paths.get(uploadDir, subDir);
            if (Files.exists(dirPath) && Files.isDirectory(dirPath)) {
                files = Files.list(dirPath)
                        .filter(Files::isRegularFile)
                        .map(path -> "/" + subDir + "/" + path.getFileName().toString())
                        .collect(Collectors.toList());
            }
        } catch (IOException e) {
            log.error("Error reading directory: {}", subDir, e);
        }
        return files;
    }

    private List<String> getAllUploadedFiles() {
        List<String> allFiles = new ArrayList<>();
        String[] subDirs = {"products", "categories", "brands", "banners", "videos"};
        
        for (String subDir : subDirs) {
            allFiles.addAll(getFilesFromDirectory(subDir));
        }
        
        return allFiles;
    }

    private Set<String> getAllUsedFiles() {
        Set<String> usedFiles = new HashSet<>();
        
        // File từ products
        List<Product> products = productRepository.findAll();
        for (Product product : products) {
            if (product.getImages() != null) {
                usedFiles.addAll(product.getImages());
            }
            if (product.getVideos() != null) {
                usedFiles.addAll(product.getVideos());
            }
        }
        
        // File từ categories
        categoryRepository.findAll().stream()
                .map(Category::getImageUrl)
                .filter(Objects::nonNull)
                .forEach(usedFiles::add);
        
        // File từ brands
        brandRepository.findAll().stream()
                .map(Brand::getLogoUrl)
                .filter(Objects::nonNull)
                .forEach(usedFiles::add);
        
        // File từ banners
        bannerRepository.findAll().stream()
                .map(Banner::getImageUrl)
                .filter(Objects::nonNull)
                .forEach(usedFiles::add);
        
        return usedFiles;
    }

    private long calculateDirectorySize(String dirPath) {
        try {
            Path path = Paths.get(dirPath);
            if (Files.exists(path) && Files.isDirectory(path)) {
                return Files.walk(path)
                        .filter(Files::isRegularFile)
                        .mapToLong(p -> {
                            try {
                                return Files.size(p);
                            } catch (IOException e) {
                                return 0L;
                            }
                        })
                        .sum();
            }
        } catch (IOException e) {
            log.error("Error calculating directory size", e);
        }
        return 0L;
    }

    @Override
    public String uploadFile(MultipartFile file, String folder) {
        try {
            log.info("Uploading file: {} to folder: {}", file.getOriginalFilename(), folder);

            // Validate file
            if (file.isEmpty()) {
                throw new RuntimeException("File không được để trống");
            }

            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                log.info("Created directory: {}", uploadDir);
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String uniqueFilename = folder + "_" + timestamp + "_" + System.currentTimeMillis() + fileExtension;

            // Save file
            Path filePath = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath);

            // Return URL
            String fileUrl = "/uploads/" + folder + "/" + uniqueFilename;
            log.info("File uploaded successfully: {}", fileUrl);

            return fileUrl;

        } catch (IOException e) {
            log.error("Error uploading file", e);
            throw new RuntimeException("Lỗi upload file: " + e.getMessage());
        }
    }

    @Override
    public List<String> uploadMultipleFiles(MultipartFile[] files, String folder) {
        List<String> uploadedUrls = new ArrayList<>();

        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                String url = uploadFile(file, folder);
                uploadedUrls.add(url);
            }
        }

        return uploadedUrls;
    }
}
