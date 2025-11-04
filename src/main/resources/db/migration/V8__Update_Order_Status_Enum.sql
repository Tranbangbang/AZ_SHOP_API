-- V8: Update Order Status Enum to include COMPLETED
-- Thêm COMPLETED status vào order_status enum

ALTER TABLE orders 
MODIFY COLUMN order_status ENUM('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED', 'COMPLETED') 
DEFAULT 'PENDING' 
COMMENT 'Trạng thái đơn hàng';
