package org.vn.az_shop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.vn.az_shop.model.ProductAttribute;

import java.util.List;

@Repository
public interface IProductAttributeRepository extends JpaRepository<ProductAttribute, Long> {
    
    // Tìm thuộc tính theo product
    List<ProductAttribute> findByProductIdOrderBySortOrderAsc(Long productId);

    // Đếm số attributes theo product ID
    long countByProductId(Long productId);

    // Tìm theo product và tên thuộc tính
    List<ProductAttribute> findByProductIdAndAttributeName(Long productId, String attributeName);
    
    // Xóa tất cả thuộc tính của product
    @Modifying
    @Transactional
    @Query("DELETE FROM ProductAttribute pa WHERE pa.product.id = :productId")
    int deleteByProductId(@Param("productId") Long productId);
    
    // Kiểm tra thuộc tính có tồn tại không
    boolean existsByProductIdAndAttributeNameAndAttributeValue(Long productId, String attributeName, String attributeValue);
    
    // Lấy tất cả tên thuộc tính unique
    @Query("SELECT DISTINCT pa.attributeName FROM ProductAttribute pa ORDER BY pa.attributeName")
    List<String> findDistinctAttributeNames();
    
    // Lấy tất cả giá trị của một thuộc tính
    @Query("SELECT DISTINCT pa.attributeValue FROM ProductAttribute pa WHERE pa.attributeName = :attributeName ORDER BY pa.attributeValue")
    List<String> findDistinctAttributeValues(@Param("attributeName") String attributeName);
    
    // Đếm số thuộc tính của product

    
    // Tìm sản phẩm có thuộc tính cụ thể
    @Query("SELECT DISTINCT pa.product.id FROM ProductAttribute pa WHERE pa.attributeName = :attributeName AND pa.attributeValue = :attributeValue")
    List<Long> findProductIdsByAttribute(@Param("attributeName") String attributeName, @Param("attributeValue") String attributeValue);
}
