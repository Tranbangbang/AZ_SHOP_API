-- Migration for Order Management System
-- V6__Create_Order_Tables.sql

-- 1. Bảng orders (Thông tin đơn hàng chính)
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    
    -- Thông tin khách hàng (Guest)
    customer_name VARCHAR(255) NOT NULL COMMENT 'Họ tên khách hàng',
    customer_email VARCHAR(255) NOT NULL COMMENT 'Email khách hàng',
    customer_phone VARCHAR(20) NOT NULL COMMENT 'Số điện thoại khách hàng',
    customer_address TEXT NOT NULL COMMENT 'Địa chỉ giao hàng',
    notes TEXT COMMENT 'Ghi chú từ khách hàng',
    order_image VARCHAR(500) COMMENT 'Hình ảnh đơn hàng từ khách hàng',

    -- Thông tin đơn hàng
    order_number VARCHAR(50) UNIQUE NOT NULL COMMENT 'Mã đơn hàng (ORD-20240816-001)',
    order_status ENUM('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED')
        DEFAULT 'PENDING' COMMENT 'Trạng thái đơn hàng',
    
    -- Thông tin tiền
    subtotal DECIMAL(15,2) NOT NULL COMMENT 'Tổng tiền hàng',
    shipping_fee DECIMAL(15,2) DEFAULT 0 COMMENT 'Phí ship',
    discount_amount DECIMAL(15,2) DEFAULT 0 COMMENT 'Số tiền giảm giá',
    total_amount DECIMAL(15,2) NOT NULL COMMENT 'Tổng thanh toán',
    
    -- Thông tin thanh toán
    payment_method ENUM('COD', 'BANK_TRANSFER', 'MOMO', 'VNPAY') 
        DEFAULT 'COD' COMMENT 'Phương thức thanh toán',
    payment_status ENUM('PENDING', 'PAID', 'FAILED', 'REFUNDED') 
        DEFAULT 'PENDING' COMMENT 'Trạng thái thanh toán',
    
    -- Thông tin giao hàng
    shipping_method VARCHAR(100) DEFAULT 'STANDARD' COMMENT 'Phương thức giao hàng',
    estimated_delivery_date DATETIME COMMENT 'Ngày dự kiến giao hàng',
    actual_delivery_date DATETIME COMMENT 'Ngày giao hàng thực tế',
    
    -- Audit fields
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Ngày tạo',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Ngày cập nhật',
    
    -- Indexes
    INDEX idx_order_number (order_number),
    INDEX idx_customer_email (customer_email),
    INDEX idx_customer_phone (customer_phone),
    INDEX idx_order_status (order_status),
    INDEX idx_payment_status (payment_status),
    INDEX idx_created_at (created_at),
    INDEX idx_total_amount (total_amount)
) COMMENT 'Bảng đơn hàng';

-- 2. Bảng order_items (Chi tiết sản phẩm trong đơn hàng)
CREATE TABLE order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    
    -- Liên kết với order
    order_id BIGINT NOT NULL COMMENT 'ID đơn hàng',
    
    -- Liên kết với product
    product_id BIGINT NOT NULL COMMENT 'ID sản phẩm',
    
    -- Snapshot data tại thời điểm order (để không bị ảnh hưởng khi product thay đổi)
    product_name VARCHAR(500) NOT NULL COMMENT 'Tên sản phẩm tại thời điểm đặt hàng',
    product_serial_number VARCHAR(255) COMMENT 'Số seri sản phẩm',
    product_image VARCHAR(500) COMMENT 'Ảnh sản phẩm chính',
    product_description TEXT COMMENT 'Mô tả sản phẩm',
    
    -- Thông tin giá (snapshot tại thời điểm order)
    unit_price DECIMAL(15,2) NOT NULL COMMENT 'Giá bán gốc',
    discount_amount DECIMAL(15,2) DEFAULT 0 COMMENT 'Số tiền giảm giá',
    discount_percent DECIMAL(5,2) DEFAULT 0 COMMENT 'Phần trăm giảm giá',
    final_unit_price DECIMAL(15,2) NOT NULL COMMENT 'Giá sau khi giảm',
    
    -- Số lượng và thành tiền
    quantity INT NOT NULL COMMENT 'Số lượng',
    line_total DECIMAL(15,2) NOT NULL COMMENT 'Thành tiền (final_unit_price * quantity)',
    
    -- Audit fields
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Ngày tạo',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Ngày cập nhật',
    
    -- Foreign keys
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    -- Note: Không tạo FK constraint cho product_id để tránh circular dependency
    -- FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT,

    -- Indexes
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id),
    INDEX idx_created_at (created_at),

    -- Unique constraint để tránh duplicate product trong cùng order
    UNIQUE KEY unique_order_product (order_id, product_id)
) COMMENT 'Bảng chi tiết sản phẩm trong đơn hàng';

-- 3. Bảng order_status_history (Lịch sử thay đổi trạng thái)
CREATE TABLE order_status_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL COMMENT 'ID đơn hàng',
    
    old_status VARCHAR(50) COMMENT 'Trạng thái cũ',
    new_status VARCHAR(50) NOT NULL COMMENT 'Trạng thái mới',
    notes TEXT COMMENT 'Ghi chú thay đổi',
    changed_by VARCHAR(255) COMMENT 'Người thay đổi (admin username hoặc CUSTOMER/SYSTEM)',
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Thời gian thay đổi',
    
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    INDEX idx_order_id (order_id),
    INDEX idx_created_at (created_at),
    INDEX idx_changed_by (changed_by)
) COMMENT 'Bảng lịch sử thay đổi trạng thái đơn hàng';

-- 4. Insert sample data (optional)
-- INSERT INTO orders (customer_name, customer_email, customer_phone, customer_address, order_number, subtotal, total_amount)
-- VALUES ('Nguyễn Văn A', 'test@example.com', '0901234567', '123 Nguyễn Huệ, Q1, HCM', 'ORD-20240816-001', 1000000, 1030000);
