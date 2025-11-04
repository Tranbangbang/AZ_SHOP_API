package org.vn.az_shop.converter;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.converters.Converter;
import org.vn.az_shop.model.Product;

public class ProductStatusConverter implements Converter<Product.ProductStatus> {

    // Phương thức này trả về kiểu dữ liệu cần chuyển đổi, trong trường hợp này là enum ProductStatus
    @Override
    public Class<?> supportJavaTypeKey() {
        return Product.ProductStatus.class;
    }

    // Phương thức này chuyển đổi giá trị từ chuỗi thành enum ProductStatus
    //@Override
    public Product.ProductStatus convertToJavaData(String value, AnalysisContext context) {
        if (value == null) {
            return Product.ProductStatus.ACTIVE;  // Giá trị mặc định nếu chuỗi là null
        }

        try {
            // Chuyển từ chuỗi thành enum (ví dụ: "ACTIVE" => ProductStatus.ACTIVE)
            return Product.ProductStatus.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            // Trường hợp giá trị chuỗi không hợp lệ
            return Product.ProductStatus.ACTIVE;  // Giá trị mặc định nếu chuỗi không hợp lệ
        }
    }

    // Phương thức này chuyển từ enum thành chuỗi để ghi vào Excel
    //@Override
    public String convertToExcelData(Product.ProductStatus value) {
        return value.name();  // Trả về tên của enum để ghi vào Excel
    }
}
