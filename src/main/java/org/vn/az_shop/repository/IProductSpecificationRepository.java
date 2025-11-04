package org.vn.az_shop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.vn.az_shop.model.ProductSpecification;

import java.util.List;

@Repository
public interface IProductSpecificationRepository extends JpaRepository<ProductSpecification, Long> {
    
    // Tìm thông số kỹ thuật theo product ID
    List<ProductSpecification> findByProductIdOrderBySpecNameAsc(Long productId);

    // Đếm số thông số theo product ID
    long countByProductId(Long productId);

    // Tìm theo product ID và tên thông số
    ProductSpecification findByProductIdAndSpecName(Long productId, String specName);
    
    // Xóa tất cả thông số của một sản phẩm
    @Modifying
    @Transactional
    @Query("DELETE FROM ProductSpecification ps WHERE ps.product.id = :productId")
    int deleteByProductId(@Param("productId") Long productId);
    
    // Kiểm tra tồn tại thông số
    boolean existsByProductIdAndSpecName(Long productId, String specName);


}
