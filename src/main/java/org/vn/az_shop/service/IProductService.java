package org.vn.az_shop.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import org.vn.az_shop.dto.request.CreateProductRequest;
import org.vn.az_shop.dto.response.ProductResponse;
import org.vn.az_shop.model.Product;
import com.alibaba.excel.EasyExcel;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface IProductService {
    
    // CRUD operations
    ProductResponse createProduct(CreateProductRequest request, Long userId);
    ProductResponse updateProduct(Long productId, CreateProductRequest request, Long userId);
    void deleteProduct(Long productId);
    ProductResponse getProductById(Long productId);
    ProductResponse getProductBySerialNumber(String serialNumber);


    //upload file excel
   // void uploadProductsFromExcel(InputStream inputStream);

    void uploadProductsFromExcel(MultipartFile file);
    // List operations
    List<ProductResponse> getAllProducts();
    List<ProductResponse> getActiveProducts();
    Page<ProductResponse> getProductsWithFilters(String keyword, Long categoryId, Long brandId,
                                               Product.ProductStatus status, BigDecimal minPrice,
                                               BigDecimal maxPrice, Pageable pageable);

    List<String> suggestProductNames(String keyword);



    // Public API với bộ lọc nâng cao
    Page<ProductResponse> getPublicProductsWithAdvancedFilters(String keyword, Long categoryId, Long brandId,
                                                             BigDecimal minPrice, BigDecimal maxPrice,
                                                             Boolean isFeatured, Boolean isLatest,
                                                             String screenSize, String caseMaterial, String color,
                                                             String version, String modelV1, Pageable pageable);


    Page<ProductResponse> getPublicProductsWithAdvancedFiltersV1(String keyword, Long categoryId, Long brandId,
                                                               BigDecimal minPrice, BigDecimal maxPrice,
                                                               Boolean isFeatured, Boolean isLatest,
                                                                 List<String> screenSize, List<String> caseMaterial, List<String> color,
                                                                 List<String> version, List<String> modelV1, Pageable pageable);



    // Apple Watch classification
    Page<ProductResponse> getAppleWatchByType(int type, Pageable pageable);
    
    // Category & Brand specific
    Page<ProductResponse> getProductsByCategory(Long categoryId, Pageable pageable);
    Page<ProductResponse> getProductsByBrand(Long brandId, Pageable pageable);
    List<ProductResponse> getRelatedProducts(Long productId, int limit);
    
    // Special lists
    List<ProductResponse> getFeaturedProducts();
    List<ProductResponse> getLatestProducts(int limit);
    List<ProductResponse> getMostViewedProducts(int limit);
    List<ProductResponse> getProductsWithDiscount(int limit);
    
    // Utility operations
    ProductResponse toggleProductStatus(Long productId, Long userId);
    ProductResponse toggleFeaturedStatus(Long productId, Long userId);
    void incrementViewCount(Long productId);
    
    // Statistics
    long getTotalProducts();
    long getActiveProductsCount();
    Map<String, Long> getProductCountByStatus();
    Map<String, Long> getProductCountByCategory();
    Map<String, Long> getProductCountByBrand();
}
