-- Create product_specifications table
CREATE TABLE product_specifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    spec_name VARCHAR(255) NOT NULL,
    spec_value VARCHAR(1000) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_product_specification_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    
    INDEX idx_product_specifications_product_id (product_id),
    INDEX idx_product_specifications_spec_name (spec_name),
    UNIQUE KEY uk_product_specification (product_id, spec_name)
);

-- Migrate existing data from fixed fields to specifications table
-- Only migrate if the fields have values
INSERT INTO product_specifications (product_id, spec_name, spec_value)
SELECT id, 'Model', model FROM products WHERE model IS NOT NULL AND model != '';

INSERT INTO product_specifications (product_id, spec_name, spec_value)
SELECT id, 'Display Size', display_size FROM products WHERE display_size IS NOT NULL AND display_size != '';

INSERT INTO product_specifications (product_id, spec_name, spec_value)
SELECT id, 'Display Type', display_type FROM products WHERE display_type IS NOT NULL AND display_type != '';

INSERT INTO product_specifications (product_id, spec_name, spec_value)
SELECT id, 'Display Resolution', display_resolution FROM products WHERE display_resolution IS NOT NULL AND display_resolution != '';

INSERT INTO product_specifications (product_id, spec_name, spec_value)
SELECT id, 'Chipset', chipset FROM products WHERE chipset IS NOT NULL AND chipset != '';

INSERT INTO product_specifications (product_id, spec_name, spec_value)
SELECT id, 'Memory', memory FROM products WHERE memory IS NOT NULL AND memory != '';

INSERT INTO product_specifications (product_id, spec_name, spec_value)
SELECT id, 'Main Camera', main_camera FROM products WHERE main_camera IS NOT NULL AND main_camera != '';

INSERT INTO product_specifications (product_id, spec_name, spec_value)
SELECT id, 'Selfie Camera', selfie_camera FROM products WHERE selfie_camera IS NOT NULL AND selfie_camera != '';

INSERT INTO product_specifications (product_id, spec_name, spec_value)
SELECT id, 'Battery Info', battery_info FROM products WHERE battery_info IS NOT NULL AND battery_info != '';

-- Drop the old fixed columns from products table
ALTER TABLE products DROP COLUMN model;
ALTER TABLE products DROP COLUMN display_size;
ALTER TABLE products DROP COLUMN display_type;
ALTER TABLE products DROP COLUMN display_resolution;
ALTER TABLE products DROP COLUMN chipset;
ALTER TABLE products DROP COLUMN memory;
ALTER TABLE products DROP COLUMN main_camera;
ALTER TABLE products DROP COLUMN selfie_camera;
ALTER TABLE products DROP COLUMN battery_info;

-- Drop old indexes
DROP INDEX IF EXISTS idx_products_model ON products;
DROP INDEX IF EXISTS idx_products_chipset ON products;
DROP INDEX IF EXISTS idx_products_memory ON products;
