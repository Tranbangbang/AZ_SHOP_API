package org.vn.az_shop.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface IMediaService {
    
    /**
     * Lấy danh sách tất cả ảnh theo từng loại
     * @return Map với key là loại (products, categories, brands, banners) và value là danh sách URL ảnh
     */
    Map<String, List<String>> getAllImages();
    
    /**
     * Lấy danh sách tất cả video theo từng loại
     * @return Map với key là loại (products, videos) và value là danh sách URL video
     */
    Map<String, List<String>> getAllVideos();
    
    /**
     * Lấy danh sách tất cả banner
     * @return Danh sách URL banner
     */
    List<String> getAllBannerImages();
    
    /**
     * Lấy tổng quan về media
     * @return Map chứa thống kê về số lượng ảnh, video, banner, dung lượng
     */
    Map<String, Object> getMediaSummary();
    
    /**
     * Dọn dẹp các file media không được sử dụng
     * @return Map chứa thông tin về số file đã xóa
     */
    Map<String, Object> cleanupUnusedMedia();

    /**
     * Upload file lên server
     * @param file File cần upload
     * @param folder Thư mục đích (vd: "orders", "products", "banners")
     * @return URL của file đã upload
     */
    String uploadFile(MultipartFile file, String folder);

    /**
     * Upload nhiều file cùng lúc
     * @param files Danh sách file cần upload
     * @param folder Thư mục đích
     * @return Danh sách URL của các file đã upload
     */
    List<String> uploadMultipleFiles(MultipartFile[] files, String folder);
}
