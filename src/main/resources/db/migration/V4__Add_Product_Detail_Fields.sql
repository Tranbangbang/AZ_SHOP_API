-- Add detailed product information fields to products table
ALTER TABLE products 
ADD COLUMN model VARCHAR(255) AFTER current_condition,
ADD COLUMN display_size VARCHAR(100) AFTER model,
ADD COLUMN display_type VARCHAR(100) AFTER display_size,
ADD COLUMN display_resolution VARCHAR(100) AFTER display_type,
ADD COLUMN chipset VARCHAR(255) AFTER display_resolution,
ADD COLUMN memory VARCHAR(255) AFTER chipset,
ADD COLUMN main_camera VARCHAR(255) AFTER memory,
ADD COLUMN selfie_camera VARCHAR(255) AFTER main_camera,
ADD COLUMN battery_info VARCHAR(255) AFTER selfie_camera;

-- Add indexes for better search performance
CREATE INDEX idx_products_model ON products(model);
CREATE INDEX idx_products_chipset ON products(chipset);
CREATE INDEX idx_products_memory ON products(memory);
