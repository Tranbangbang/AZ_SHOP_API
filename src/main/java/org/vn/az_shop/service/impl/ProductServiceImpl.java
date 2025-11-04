package org.vn.az_shop.service.impl;

import com.alibaba.excel.EasyExcel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.vn.az_shop.dto.request.CreateProductRequest;
import org.vn.az_shop.dto.request.ProductAttributeRequest;
import org.vn.az_shop.dto.request.ProductSpecificationRequest;
import org.vn.az_shop.dto.response.ProductAttributeResponse;
import org.vn.az_shop.dto.response.ProductResponse;
import org.vn.az_shop.dto.response.ProductSpecificationResponse;
import org.vn.az_shop.exception.ResourceNotFoundException;
import org.vn.az_shop.model.*;
import org.vn.az_shop.repository.*;
import org.vn.az_shop.service.IProductService;
import org.vn.az_shop.utils.SecurityUtil;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
@Transactional
public class ProductServiceImpl implements IProductService {

    @Autowired
    private IProductRepository productRepository;

    @Autowired
    private ICategoryRepository categoryRepository;

    @Autowired
    private IBrandRepository brandRepository;

    @Autowired
    private IAccountRepository accountRepository;

    @Autowired
    private IProductAttributeRepository productAttributeRepository;

    @Autowired
    private IProductSpecificationRepository productSpecificationRepository;

    @Autowired
    private IOrderItemRepository orderItemRepository;
    @Override
    public ProductResponse createProduct(CreateProductRequest request, Long userId) {
        try {
            log.info("Creating product: {}", request.getName());

            // Validate user
            Account user = accountRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

            // Validate category
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục"));

            // Validate brand
            Brand brand = brandRepository.findById(request.getBrandId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu"));

            // Check serial number exists
            if (productRepository.existsBySerialNumber(request.getSerialNumber())) {
                throw new RuntimeException("Số seri đã tồn tại: " + request.getSerialNumber());
            }


            // Create product
            Product product = Product.builder()
                    .name(request.getName())
                    .serialNumber(request.getSerialNumber())
                    .description(request.getDescription())
                    .category(category)
                    .brand(brand)
                    .status(request.getStatus())
                    .costPrice(request.getCostPrice())
                    .sellingPrice(request.getSellingPrice())
                    .images(request.getImages())
                    .videos(request.getVideos())
                    .isFeatured(request.getIsFeatured())
                    .currentCondition(request.getCurrentCondition())
                    .screenSize(request.getScreenSize())
                    .caseMaterial(request.getCaseMaterial())
                    .color(request.getColor())
                    .version(request.getVersion())
                    .modelV1(request.getModelV1())
                    .build();

            // Set discount amount và tự động tính discount percent
            product.setDiscountAmountAndCalculatePercent(request.getDiscountAmount());

            Product savedProduct = productRepository.save(product);

            // Create specifications
            if (request.getSpecifications() != null && !request.getSpecifications().isEmpty()) {
                createProductSpecifications(savedProduct, request.getSpecifications());
            }

            // Create attributes
            if (request.getAttributes() != null && !request.getAttributes().isEmpty()) {
                createProductAttributes(savedProduct, request.getAttributes());
            }

            log.info("Product created successfully with ID: {}", savedProduct.getId());
            return convertToProductResponse(savedProduct);

        } catch (ResourceNotFoundException e) {
            log.error("Resource not found", e);
            throw e;
        } catch (Exception e) {
            log.error("Error creating product", e);
            throw new RuntimeException("Đã xảy ra lỗi khi tạo sản phẩm: " + e.getMessage());
        }
    }

    @Override
    public void uploadProductsFromExcel(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            // Đọc dữ liệu từ file Excel
            List<CreateProductRequest> productRequests = EasyExcel.read(inputStream)
                    .head(CreateProductRequest.class) // Đọc dữ liệu vào đối tượng CreateProductRequest
                    .sheet()
                    .doReadSync();  // Đọc toàn bộ sheet

            // Duyệt qua danh sách các sản phẩm và tạo sản phẩm
            for (CreateProductRequest productRequest : productRequests) {
                // Gọi phương thức tạo sản phẩm từ request
                createProduct(productRequest, SecurityUtil.getCurrentUserId());
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi khi xử lý file Excel: " + e.getMessage());
        }
    }


    /*public void uploadProductsFromExcel(InputStream inputStream) {
        try {
            List<CreateProductRequest> products = EasyExcel.read(inputStream)
                    .head(CreateProductRequest.class) // Lấy header từ class CreateProductRequest
                    .sheet()
                    .doReadSync();  // Đọc toàn bộ dữ liệu từ sheet

            for (CreateProductRequest productRequest : products) {
                // Kiểm tra và tạo sản phẩm từ từng request
                createProduct(productRequest, SecurityUtil.getCurrentUserId());
            }
        } catch (Exception e) {
            log.error("Error reading excel file", e);
            throw new RuntimeException("Lỗi khi xử lý file Excel");
        }
    }*/
    @Override
    @Transactional
    public ProductResponse updateProduct(Long productId, CreateProductRequest request, Long userId) {
        try {
            log.info("Updating product with ID: {}", productId);

            // 1. Validate tất cả trước khi thực hiện thay đổi
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm"));

            Account user = accountRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục"));

            Brand brand = brandRepository.findById(request.getBrandId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu"));

            // Check serial number exists (exclude current product)
            if (!request.getSerialNumber().equals(product.getSerialNumber()) &&
                productRepository.existsBySerialNumber(request.getSerialNumber())) {
                throw new RuntimeException("Số seri đã tồn tại: " + request.getSerialNumber());
            }

            // 2. Validate specifications và attributes trước khi xóa dữ liệu cũ
            if (request.getSpecifications() != null) {
                for (var spec : request.getSpecifications()) {
                    if (spec.getSpecName() == null || spec.getSpecName().trim().isEmpty()) {
                        throw new RuntimeException("Tên thông số kỹ thuật không được để trống");
                    }
                    if (spec.getSpecValue() == null || spec.getSpecValue().trim().isEmpty()) {
                        throw new RuntimeException("Giá trị thông số kỹ thuật không được để trống");
                    }
                }
            }

            if (request.getAttributes() != null) {
                for (var attr : request.getAttributes()) {
                    if (attr.getName() == null || attr.getName().trim().isEmpty()) {
                        throw new RuntimeException("Tên thuộc tính không được để trống");
                    }
                    if (attr.getValue() == null || attr.getValue().trim().isEmpty()) {
                        throw new RuntimeException("Giá trị thuộc tính không được để trống");
                    }
                }
            }

            // 3. Bắt đầu cập nhật trong transaction
            // Update product fields
            product.setName(request.getName());
            product.setSerialNumber(request.getSerialNumber());
            product.setDescription(request.getDescription());
            product.setCategory(category);
            product.setBrand(brand);
            product.setStatus(request.getStatus());
            product.setCostPrice(request.getCostPrice());
            product.setSellingPrice(request.getSellingPrice());
            product.setImages(request.getImages());
            product.setVideos(request.getVideos());
            product.setIsFeatured(request.getIsFeatured());
            product.setCurrentCondition(request.getCurrentCondition());
            product.setScreenSize(request.getScreenSize());
            product.setCaseMaterial(request.getCaseMaterial());
            product.setColor(request.getColor());
            product.setVersion(request.getVersion());
            product.setModelV1(request.getModelV1());

            // Set discount amount và tự động tính discount percent
            product.setDiscountAmountAndCalculatePercent(request.getDiscountAmount());

            // 4. Save product trước
            Product updatedProduct = productRepository.save(product);

            // 5. Update specifications - chỉ xóa và tạo mới nếu có dữ liệu mới
            try {
                updateProductSpecifications(updatedProduct, request.getSpecifications());
            } catch (Exception e) {
                log.error("Error updating product specifications", e);
                throw new RuntimeException("Lỗi cập nhật thông số kỹ thuật: " + e.getMessage());
            }

            // 6. Update attributes - chỉ xóa và tạo mới nếu có dữ liệu mới
            try {
                updateProductAttributes(updatedProduct, request.getAttributes());
            } catch (Exception e) {
                log.error("Error updating product attributes", e);
                throw new RuntimeException("Lỗi cập nhật thuộc tính sản phẩm: " + e.getMessage());
            }

            log.info("Product updated successfully with ID: {}", updatedProduct.getId());
            return convertToProductResponse(updatedProduct);

        } catch (ResourceNotFoundException e) {
            log.error("Resource not found", e);
            throw e;
        } catch (Exception e) {
            log.error("Error updating product", e);
            throw new RuntimeException("Đã xảy ra lỗi khi cập nhật sản phẩm: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteProduct(Long productId) {
        try {
            log.info("=== STARTING DELETE PRODUCT ID: {} ===", productId);

            // Validate product exists
            boolean exists = productRepository.existsById(productId);
            if (!exists) {
                log.error("Product not found with ID: {}", productId);
                throw new ResourceNotFoundException("Không tìm thấy sản phẩm");
            }
            log.info("Product exists, proceeding with delete...");

            // Check for foreign key constraints
            log.info("Checking foreign key constraints...");

            // Get product for soft delete
            Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm"));

            // Check if already deleted
            if (product.getStatus() == Product.ProductStatus.DELETED) {
                log.warn("Product ID {} already deleted", productId);
                return;
            }

            // Check if product is in any orders
            long orderItemCount = orderItemRepository.countByProductId(productId);
            log.info("Product ID {} is in {} orders", productId, orderItemCount);

            if (orderItemCount > 0) {
                log.info("Product has orders - using SOFT DELETE");
                // Soft delete: chỉ đổi status
                product.setStatus(Product.ProductStatus.DELETED);
                productRepository.save(product);
                log.info("=== SOFT DELETE SUCCESSFUL - Product ID {} marked as DELETED ===", productId);
                return;
            }

            log.info("No order items found, using HARD DELETE");

            // Check specifications count
            long specCount = productSpecificationRepository.countByProductId(productId);
            log.info("Found {} specifications to delete", specCount);

            // Check attributes count
            long attrCount = productAttributeRepository.countByProductId(productId);
            log.info("Found {} attributes to delete", attrCount);

            // Method 1: Manual delete với detailed logging
            try {
                log.info("Step 1: Deleting product specifications...");
                int specCount1 = productSpecificationRepository.deleteByProductId(productId);
                log.info("Deleted {} specifications", specCount1);

                log.info("Step 2: Deleting product attributes...");
                int attrCount1 = productAttributeRepository.deleteByProductId(productId);
                log.info("Deleted {} attributes", attrCount1);

                log.info("Step 3: Deleting product...");
                productRepository.deleteById(productId);
                productRepository.flush();

                // Verify deletion
                boolean stillExists = productRepository.existsById(productId);
                if (stillExists) {
                    log.error("CRITICAL: Product still exists after delete! ID: {}", productId);
                    throw new RuntimeException("Sản phẩm vẫn tồn tại sau khi xóa - có thể do constraint");
                }

                log.info("=== PRODUCT DELETED SUCCESSFULLY ID: {} ===", productId);

            } catch (Exception deleteException) {
                log.error("Delete operation failed for product ID: {}", productId, deleteException);
                throw new RuntimeException("Không thể xóa sản phẩm: " + deleteException.getMessage());
            }

        } catch (ResourceNotFoundException e) {
            log.error("Product not found", e);
            throw e;
        } catch (Exception e) {
            log.error("Error deleting product ID: {}", productId, e);
            throw new RuntimeException("Đã xảy ra lỗi khi xóa sản phẩm: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm"));
        return convertToProductResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductBySerialNumber(String serialNumber) {
        Product product = productRepository.findBySerialNumber(serialNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm"));
        return convertToProductResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        List<Product> products = productRepository.findAll();
        return products.stream()
                .filter(product -> product.getStatus() != Product.ProductStatus.DELETED) // Loại trừ DELETED
                .map(this::convertToProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getActiveProducts() {
        List<Product> products = productRepository.findByStatusOrderByCreatedAtDesc(Product.ProductStatus.ACTIVE);
        return products.stream()
                .map(this::convertToProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> suggestProductNames(String keyword) {
        List<Product> products = productRepository.findByNameContainingIgnoreCase(keyword);
        return products.stream()
                .map(Product::getName) // chỉ lấy tên sản phẩm
                .distinct() // tránh trùng lặp
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsWithFilters(String keyword, Long categoryId, Long brandId,
                                                       Product.ProductStatus status, BigDecimal minPrice,
                                                       BigDecimal maxPrice, Pageable pageable) {
        Page<Product> products = productRepository.findWithFilters(keyword, categoryId, brandId, status, minPrice, maxPrice, pageable);
        return products.map(this::convertToProductResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getPublicProductsWithAdvancedFilters(String keyword, Long categoryId, Long brandId,
                                                                    BigDecimal minPrice, BigDecimal maxPrice,
                                                                    Boolean isFeatured, Boolean isLatest,
                                                                    String screenSize, String caseMaterial, String color,
                                                                    String version, String modelV1, Pageable pageable) {
        try {
            log.info("Getting public products with advanced filters - keyword: {}, categoryId: {}, brandId: {}, " +
                    "minPrice: {}, maxPrice: {}, isFeatured: {}, isLatest: {}, " +
                    "screenSize: {}, caseMaterial: {}, color: {}, version: {}, modelV1: {}",
                    keyword, categoryId, brandId, minPrice, maxPrice, isFeatured, isLatest,
                    screenSize, caseMaterial, color, version, modelV1);

            Page<Product> products;

            // Nếu isLatest = true, override sort để sắp xếp theo ngày tạo mới nhất
            if (Boolean.TRUE.equals(isLatest)) {
                Sort latestSort = Sort.by(Sort.Direction.DESC, "createdAt");
                Pageable latestPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), latestSort);
                products = productRepository.findPublicProductsWithAdvancedFilters(
                        keyword, categoryId, brandId, minPrice, maxPrice, isFeatured,
                        screenSize, caseMaterial, color, version, modelV1, latestPageable);
            } else {
                products = productRepository.findPublicProductsWithAdvancedFilters(
                        keyword, categoryId, brandId, minPrice, maxPrice, isFeatured,
                        screenSize, caseMaterial, color, version, modelV1, pageable);
            }

            log.info("Found {} products with advanced filters", products.getTotalElements());
            return products.map(this::convertToProductResponse);

        } catch (Exception e) {
            log.error("Error getting public products with advanced filters", e);
            throw new RuntimeException("Đã xảy ra lỗi khi lấy danh sách sản phẩm: " + e.getMessage());
        }
    }



    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getPublicProductsWithAdvancedFiltersV1(String keyword, Long categoryId, Long brandId,
                                                                      BigDecimal minPrice, BigDecimal maxPrice,
                                                                      Boolean isFeatured, Boolean isLatest,
                                                                        List<String> screenSize, List<String> caseMaterial, List<String> color,
                                                                        List<String> version, List<String> modelV1, Pageable pageable) {
        try {
            log.info("Getting public products with advanced filters - keyword: {}, categoryId: {}, brandId: {}, " +
                            "minPrice: {}, maxPrice: {}, isFeatured: {}, isLatest: {}, " +
                            "screenSize: {}, caseMaterial: {}, color: {}, version: {}, modelV1: {}",
                    keyword, categoryId, brandId, minPrice, maxPrice, isFeatured, isLatest,
                    screenSize, caseMaterial, color, version, modelV1);

            Page<Product> products;

            // Nếu isLatest = true, override sort để sắp xếp theo ngày tạo mới nhất
            if (Boolean.TRUE.equals(isLatest)) {
                Sort latestSort = Sort.by(Sort.Direction.DESC, "createdAt");
                Pageable latestPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), latestSort);
                products = productRepository.findPublicProductsWithAdvancedFiltersV1(
                        keyword, categoryId, brandId, minPrice, maxPrice, isFeatured,
                        screenSize, caseMaterial, color, version, modelV1, latestPageable);
            } else {
                products = productRepository.findPublicProductsWithAdvancedFiltersV1(
                        keyword, categoryId, brandId, minPrice, maxPrice, isFeatured,
                        screenSize, caseMaterial, color, version, modelV1, pageable);
            }

            log.info("Found {} products with advanced filters", products.getTotalElements());
            return products.map(this::convertToProductResponse);

        } catch (Exception e) {
            log.error("Error getting public products with advanced filters", e);
            throw new RuntimeException("Đã xảy ra lỗi khi lấy danh sách sản phẩm: " + e.getMessage());
        }
    }



    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAppleWatchByType(int type, Pageable pageable) {
        try {
            log.info("Getting Apple Watch by type: {} (1=Thời trang, 2=Thể thao)", type);

            Page<Product> productPage;

            if (type == 1) {
                // Apple Watch Thời trang: caseMaterial = "thép" AND color = "hồng"
                productPage = productRepository.findAppleWatchFashion(pageable);
                log.info("Found {} Apple Watch Thời trang products using repository query", productPage.getTotalElements());
            } else if (type == 2) {
                // Apple Watch Thể thao: modelV1 = "ultra", "se1", "se2"
                productPage = productRepository.findAppleWatchSport(pageable);
                log.info("Found {} Apple Watch Thể thao products using repository query", productPage.getTotalElements());
            } else {
                throw new IllegalArgumentException("Type phải là 1 (Thời trang) hoặc 2 (Thể thao)");
            }

            return productPage.map(this::convertToProductResponse);

        } catch (Exception e) {
            log.error("Error getting Apple Watch by type: {}", type, e);
            throw new RuntimeException("Đã xảy ra lỗi khi lấy Apple Watch: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByCategory(Long categoryId, Pageable pageable) {
        Page<Product> products = productRepository.findByCategoryIdAndStatusOrderByCreatedAtDesc(categoryId, Product.ProductStatus.ACTIVE, pageable);
        return products.map(this::convertToProductResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByBrand(Long brandId, Pageable pageable) {
        Page<Product> products = productRepository.findByBrandIdAndStatusOrderByCreatedAtDesc(brandId, Product.ProductStatus.ACTIVE, pageable);
        return products.map(this::convertToProductResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getRelatedProducts(Long productId, int limit) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm"));

        List<Product> relatedProducts = productRepository.findRelatedProducts(
                product.getCategory().getId(), productId, Product.ProductStatus.ACTIVE, PageRequest.of(0, limit));

        return relatedProducts.stream()
                .map(this::convertToProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getFeaturedProducts() {
        List<Product> products = productRepository.findByIsFeaturedAndStatusOrderByCreatedAtDesc(true, Product.ProductStatus.ACTIVE);
        return products.stream()
                .map(this::convertToProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getLatestProducts(int limit) {
        List<Product> products = productRepository.findTop10ByStatusOrderByCreatedAtDesc(Product.ProductStatus.ACTIVE);
        return products.stream()
                .limit(limit)
                .map(this::convertToProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getMostViewedProducts(int limit) {
        List<Product> products = productRepository.findTop10ByStatusOrderByViewCountDesc(Product.ProductStatus.ACTIVE);
        return products.stream()
                .limit(limit)
                .map(this::convertToProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsWithDiscount(int limit) {
        List<Product> products = productRepository.findProductsWithDiscount(Product.ProductStatus.ACTIVE, PageRequest.of(0, limit));
        return products.stream()
                .map(this::convertToProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProductResponse toggleProductStatus(Long productId, Long userId) {
        try {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm"));

            Account user = accountRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

            // Toggle between ACTIVE and INACTIVE
            Product.ProductStatus newStatus = product.getStatus() == Product.ProductStatus.ACTIVE ?
                    Product.ProductStatus.INACTIVE : Product.ProductStatus.ACTIVE;

            product.setStatus(newStatus);

            Product updatedProduct = productRepository.save(product);
            log.info("Product status toggled: ID={}, newStatus={}", productId, newStatus);

            return convertToProductResponse(updatedProduct);

        } catch (Exception e) {
            log.error("Error toggling product status", e);
            throw new RuntimeException("Đã xảy ra lỗi khi thay đổi trạng thái sản phẩm: " + e.getMessage());
        }
    }

    @Override
    public ProductResponse toggleFeaturedStatus(Long productId, Long userId) {
        try {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm"));

            Account user = accountRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

            product.setIsFeatured(!product.getIsFeatured());

            Product updatedProduct = productRepository.save(product);
            log.info("Product featured status toggled: ID={}, newStatus={}", productId, updatedProduct.getIsFeatured());

            return convertToProductResponse(updatedProduct);

        } catch (Exception e) {
            log.error("Error toggling product featured status", e);
            throw new RuntimeException("Đã xảy ra lỗi khi thay đổi trạng thái nổi bật: " + e.getMessage());
        }
    }

    @Override
    public void incrementViewCount(Long productId) {
        try {
            productRepository.incrementViewCount(productId);
            log.debug("View count incremented for product ID: {}", productId);
        } catch (Exception e) {
            log.error("Error incrementing view count", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public long getTotalProducts() {
        return productRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long getActiveProductsCount() {
        return productRepository.findByStatusOrderByCreatedAtDesc(Product.ProductStatus.ACTIVE).size();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getProductCountByStatus() {
        List<Object[]> results = productRepository.countByStatus();
        Map<String, Long> statusCount = new HashMap<>();
        for (Object[] result : results) {
            Product.ProductStatus status = (Product.ProductStatus) result[0];
            Long count = (Long) result[1];
            statusCount.put(status.getDisplayName(), count);
        }
        return statusCount;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getProductCountByCategory() {
        List<Object[]> results = productRepository.countByCategory();
        Map<String, Long> categoryCount = new HashMap<>();
        for (Object[] result : results) {
            String categoryName = (String) result[0];
            Long count = (Long) result[1];
            categoryCount.put(categoryName, count);
        }
        return categoryCount;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getProductCountByBrand() {
        List<Object[]> results = productRepository.countByBrand();
        Map<String, Long> brandCount = new HashMap<>();
        for (Object[] result : results) {
            String brandName = (String) result[0];
            Long count = (Long) result[1];
            brandCount.put(brandName, count);
        }
        return brandCount;
    }

    // Helper methods
    private void createProductSpecifications(Product product, List<ProductSpecificationRequest> specificationRequests) {
        for (ProductSpecificationRequest specRequest : specificationRequests) {
            ProductSpecification specification = ProductSpecification.builder()
                    .product(product)
                    .specName(specRequest.getSpecName())
                    .specValue(specRequest.getSpecValue())
                    .build();
            productSpecificationRepository.save(specification);
        }
    }

    private void updateProductSpecifications(Product product, List<ProductSpecificationRequest> specificationRequests) {
        // Debug: Đếm specifications trước khi xóa
        long countBefore = productSpecificationRepository.countByProductId(product.getId());
        log.info("Product ID {} has {} specifications before delete", product.getId(), countBefore);

        // Xóa tất cả specifications cũ
        log.info("Deleting old specifications for product ID: {}", product.getId());
        productSpecificationRepository.deleteByProductId(product.getId());
        productSpecificationRepository.flush(); // Đảm bảo delete được thực hiện ngay

        // Debug: Đếm specifications sau khi xóa
        long countAfter = productSpecificationRepository.countByProductId(product.getId());
        log.info("Product ID {} has {} specifications after delete", product.getId(), countAfter);

        // Tạo mới nếu có dữ liệu
        if (specificationRequests != null && !specificationRequests.isEmpty()) {
            log.info("Creating {} new specifications for product ID: {}", specificationRequests.size(), product.getId());
            createProductSpecifications(product, specificationRequests);

            // Debug: Đếm specifications sau khi tạo mới
            long countFinal = productSpecificationRepository.countByProductId(product.getId());
            log.info("Product ID {} has {} specifications after create", product.getId(), countFinal);
        } else {
            log.info("No specifications provided, all old specifications removed for product ID: {}", product.getId());
        }
    }

    private void updateProductAttributes(Product product, List<ProductAttributeRequest> attributeRequests) {
        // Debug: Đếm attributes trước khi xóa
        long countBefore = productAttributeRepository.countByProductId(product.getId());
        log.info("Product ID {} has {} attributes before delete", product.getId(), countBefore);

        // Xóa tất cả attributes cũ
        log.info("Deleting old attributes for product ID: {}", product.getId());
        productAttributeRepository.deleteByProductId(product.getId());
        productAttributeRepository.flush(); // Đảm bảo delete được thực hiện ngay

        // Debug: Đếm attributes sau khi xóa
        long countAfter = productAttributeRepository.countByProductId(product.getId());
        log.info("Product ID {} has {} attributes after delete", product.getId(), countAfter);

        // Tạo mới nếu có dữ liệu
        if (attributeRequests != null && !attributeRequests.isEmpty()) {
            log.info("Creating {} new attributes for product ID: {}", attributeRequests.size(), product.getId());
            createProductAttributes(product, attributeRequests);

            // Debug: Đếm attributes sau khi tạo mới
            long countFinal = productAttributeRepository.countByProductId(product.getId());
            log.info("Product ID {} has {} attributes after create", product.getId(), countFinal);
        } else {
            log.info("No attributes provided, all old attributes removed for product ID: {}", product.getId());
        }
    }

    private void createProductAttributes(Product product, List<ProductAttributeRequest> attributeRequests) {
        for (int i = 0; i < attributeRequests.size(); i++) {
            ProductAttributeRequest attrRequest = attributeRequests.get(i);
            ProductAttribute attribute = ProductAttribute.builder()
                    .product(product)
                    .attributeName(attrRequest.getName())
                    .attributeValue(attrRequest.getValue())
                    .sortOrder(attrRequest.getSortOrder() != null ? attrRequest.getSortOrder() : i + 1)
                    .build();
            productAttributeRepository.save(attribute);
        }
    }

    private ProductResponse convertToProductResponse1(Product product) {
        ProductResponse.ProductResponseBuilder builder = ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .serialNumber(product.getSerialNumber())
                .description(product.getDescription())
                .status(product.getStatus())
                .statusDisplayName(product.getStatus().getDisplayName())
                .costPrice(product.getCostPrice())
                .sellingPrice(product.getSellingPrice())
                .discountPercent(product.getDiscountPercent())
                .finalPrice(product.getFinalPrice())
                .profit(product.getProfit())
                .profitPercent(product.getProfitPercent())
                .images(product.getImages())
                .videos(product.getVideos())
                .viewCount(product.getViewCount())
                .isFeatured(product.getIsFeatured())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt());

        // Add category info
        if (product.getCategory() != null) {
            builder.categoryId(product.getCategory().getId())
                    .categoryName(product.getCategory().getName())
                    .categorySlug(product.getCategory().getSlug());
        }

        // Add brand info
        if (product.getBrand() != null) {
            builder.brandId(product.getBrand().getId())
                    .brandName(product.getBrand().getName())
                    .brandSlug(product.getBrand().getSlug())
                    .brandLogoUrl(product.getBrand().getLogoUrl());
        }


        // Add attributes
        List<ProductAttribute> attributes = productAttributeRepository.findByProductIdOrderBySortOrderAsc(product.getId());
        List<ProductAttributeResponse> attributeResponses = attributes.stream()
                .map(attr -> ProductAttributeResponse.builder()
                        .id(attr.getId())
                        .name(attr.getAttributeName())
                        .value(attr.getAttributeValue())
                        .sortOrder(attr.getSortOrder())
                        .build())
                .collect(Collectors.toList());
        builder.attributes(attributeResponses);

        return builder.build();
    }

    private ProductResponse convertToProductResponse(Product product) {
        ProductResponse.ProductResponseBuilder builder = ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .serialNumber(product.getSerialNumber())
                .description(product.getDescription())
                .status(product.getStatus())
                .statusDisplayName(product.getStatus().getDisplayName())
                .costPrice(product.getCostPrice())
                .sellingPrice(product.getSellingPrice())
                .discountAmount(product.getDiscountAmount())
                .discountPercent(product.getDiscountPercent())
                .finalPrice(product.getFinalPrice())
                .profit(product.getProfit())
                .profitPercent(product.getProfitPercent())
                .images(product.getImages())
                .videos(product.getVideos())
                .viewCount(product.getViewCount())
                .isFeatured(product.getIsFeatured())
                .currentCondition(product.getCurrentCondition())
                .screenSize(product.getScreenSize())
                .caseMaterial(product.getCaseMaterial())
                .color(product.getColor())
                .version(product.getVersion())
                .modelV1(product.getModelV1())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt());

        // Add category info
        if (product.getCategory() != null) {
            builder.categoryId(product.getCategory().getId())
                    .categoryName(product.getCategory().getName())
                    .categoryDescription(product.getCategory().getDescription())
                    .categorySlug(product.getCategory().getSlug());
        }

        // Add brand info
        if (product.getBrand() != null) {
            builder.brandId(product.getBrand().getId())
                    .brandName(product.getBrand().getName())
                    .brandSlug(product.getBrand().getSlug())
                    .brandLogoUrl(product.getBrand().getLogoUrl());
        }


        // Add specifications
        List<ProductSpecification> specifications = productSpecificationRepository.findByProductIdOrderBySpecNameAsc(product.getId());
        List<ProductSpecificationResponse> specificationResponses = specifications.stream()
                .map(spec -> ProductSpecificationResponse.builder()
                        .id(spec.getId())
                        .specName(spec.getSpecName())
                        .specValue(spec.getSpecValue())
                        .createdAt(spec.getCreatedAt())
                        .updatedAt(spec.getUpdatedAt())
                        .build())
                .collect(Collectors.toList());
        builder.specifications(specificationResponses);

        // Add attributes
        List<ProductAttribute> attributes = productAttributeRepository.findByProductIdOrderBySortOrderAsc(product.getId());
        List<ProductAttributeResponse> attributeResponses = attributes.stream()
                .map(attr -> ProductAttributeResponse.builder()
                        .id(attr.getId())
                        .name(attr.getAttributeName())
                        .value(attr.getAttributeValue())
                        .sortOrder(attr.getSortOrder())
                        .build())
                .collect(Collectors.toList());
        builder.attributes(attributeResponses);

        return builder.build();
    }
}
