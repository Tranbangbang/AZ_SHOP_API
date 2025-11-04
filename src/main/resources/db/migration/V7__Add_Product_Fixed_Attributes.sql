-- Migration to add fixed product attributes
-- V7__Add_Product_Fixed_Attributes.sql

-- Add new columns to products table
ALTER TABLE products
ADD COLUMN screen_size VARCHAR(255) COMMENT 'Kích thước màn hình',
ADD COLUMN case_material VARCHAR(255) COMMENT 'Chất liệu vỏ',
ADD COLUMN color VARCHAR(255) COMMENT 'Màu sắc',
ADD COLUMN version VARCHAR(255) COMMENT 'Phiên bản',
ADD COLUMN model_v1 VARCHAR(255) COMMENT 'Model phiên bản 1',
ADD COLUMN discount_amount DECIMAL(15,2) DEFAULT 0 COMMENT 'Số tiền giảm giá';

-- Add indexes for better query performance
CREATE INDEX idx_products_screen_size ON products(screen_size);
CREATE INDEX idx_products_case_material ON products(case_material);
CREATE INDEX idx_products_color ON products(color);
CREATE INDEX idx_products_version ON products(version);
CREATE INDEX idx_products_model_v1 ON products(model_v1);
CREATE INDEX idx_products_discount_amount ON products(discount_amount);

-- Optional: Update existing products with default values if needed
-- UPDATE products SET 
--     screen_size = 'N/A',
--     case_material = 'N/A', 
--     color = 'N/A',
--     version = 'N/A',
--     model_v1 = 'N/A'
-- WHERE screen_size IS NULL;
