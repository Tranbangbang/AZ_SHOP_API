-- Create expenses table
CREATE TABLE expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    expense_name VARCHAR(255) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    expense_type VARCHAR(50) NOT NULL,
    description TEXT,
    expense_date DATETIME NOT NULL,
    receipt_url VARCHAR(500),
    reference_number VARCHAR(100),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    approved_by BIGINT,
    approved_at DATETIME,
    notes TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    
    CONSTRAINT fk_expense_created_by FOREIGN KEY (created_by) REFERENCES accounts(id),
    CONSTRAINT fk_expense_updated_by FOREIGN KEY (updated_by) REFERENCES accounts(id),
    CONSTRAINT fk_expense_approved_by FOREIGN KEY (approved_by) REFERENCES accounts(id),
    
    INDEX idx_expense_type (expense_type),
    INDEX idx_expense_status (status),
    INDEX idx_expense_date (expense_date),
    INDEX idx_expense_created_by (created_by),
    INDEX idx_expense_reference_number (reference_number)
);

-- Create policies table
CREATE TABLE policies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    policy_type VARCHAR(50) NOT NULL,
    title VARCHAR(500) NOT NULL,
    content TEXT NOT NULL,
    short_description VARCHAR(1000),
    version VARCHAR(50) NOT NULL DEFAULT '1.0',
    effective_date DATETIME NOT NULL,
    expiry_date DATETIME,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    is_current BOOLEAN NOT NULL DEFAULT FALSE,
    approval_required BOOLEAN NOT NULL DEFAULT TRUE,
    approved_by BIGINT,
    approved_at DATETIME,
    published_at DATETIME,
    tags VARCHAR(500),
    priority INT NOT NULL DEFAULT 0,
    view_count BIGINT NOT NULL DEFAULT 0,
    language VARCHAR(10) NOT NULL DEFAULT 'vi',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    
    CONSTRAINT fk_policy_created_by FOREIGN KEY (created_by) REFERENCES accounts(id),
    CONSTRAINT fk_policy_updated_by FOREIGN KEY (updated_by) REFERENCES accounts(id),
    CONSTRAINT fk_policy_approved_by FOREIGN KEY (approved_by) REFERENCES accounts(id),
    
    INDEX idx_policy_type (policy_type),
    INDEX idx_policy_status (status),
    INDEX idx_policy_current (policy_type, is_current),
    INDEX idx_policy_effective_date (effective_date),
    INDEX idx_policy_expiry_date (expiry_date),
    INDEX idx_policy_created_by (created_by),
    INDEX idx_policy_version (policy_type, version),
    INDEX idx_policy_view_count (view_count),
    
    UNIQUE KEY uk_policy_type_version (policy_type, version)
);

-- Insert sample expense types data
INSERT INTO expenses (expense_name, amount, expense_type, description, expense_date, status, created_by, updated_by) VALUES
('Mua văn phòng phẩm tháng 8', 500000.00, 'OFFICE_SUPPLIES', 'Mua giấy A4, bút, kẹp tài liệu', '2024-08-01 10:00:00', 'APPROVED', 1, 1),
('Chi phí quảng cáo Facebook', 2000000.00, 'ADVERTISING', 'Chạy quảng cáo sản phẩm mới', '2024-08-02 14:30:00', 'APPROVED', 1, 1),
('Thuê mặt bằng tháng 8', 15000000.00, 'RENT', 'Tiền thuê cửa hàng', '2024-08-01 09:00:00', 'PAID', 1, 1);

-- Insert sample policies data
INSERT INTO policies (policy_type, title, content, short_description, version, effective_date, status, is_current, created_by, updated_by) VALUES
('WARRANTY', 'Chính sách bảo hành sản phẩm', 
'<h2>Chính sách bảo hành</h2>
<p>Chúng tôi cam kết bảo hành sản phẩm trong thời gian quy định:</p>
<ul>
<li>Điện tử: 12 tháng</li>
<li>Thời trang: 6 tháng</li>
<li>Gia dụng: 24 tháng</li>
</ul>
<h3>Điều kiện bảo hành:</h3>
<p>1. Sản phẩm còn trong thời hạn bảo hành</p>
<p>2. Có hóa đơn mua hàng</p>
<p>3. Lỗi do nhà sản xuất</p>', 
'Chính sách bảo hành sản phẩm với thời gian từ 6-24 tháng tùy loại sản phẩm', 
'1.0', '2024-08-01 00:00:00', 'PUBLISHED', TRUE, 1, 1),

('RETURN', 'Chính sách đổi trả hàng', 
'<h2>Chính sách đổi trả</h2>
<p>Khách hàng có thể đổi trả sản phẩm trong vòng 7 ngày kể từ ngày mua:</p>
<h3>Điều kiện đổi trả:</h3>
<ul>
<li>Sản phẩm chưa qua sử dụng</li>
<li>Còn nguyên tem mác, bao bì</li>
<li>Có hóa đơn mua hàng</li>
</ul>
<h3>Quy trình đổi trả:</h3>
<p>1. Liên hệ hotline: 1900-xxxx</p>
<p>2. Gửi sản phẩm về cửa hàng</p>
<p>3. Kiểm tra và xử lý trong 3-5 ngày</p>', 
'Chính sách đổi trả trong vòng 7 ngày với điều kiện sản phẩm chưa sử dụng', 
'1.0', '2024-08-01 00:00:00', 'PUBLISHED', TRUE, 1, 1),

('PRIVACY', 'Chính sách bảo mật thông tin', 
'<h2>Chính sách bảo mật</h2>
<p>Chúng tôi cam kết bảo vệ thông tin cá nhân của khách hàng:</p>
<h3>Thông tin thu thập:</h3>
<ul>
<li>Họ tên, số điện thoại</li>
<li>Địa chỉ email, địa chỉ giao hàng</li>
<li>Lịch sử mua hàng</li>
</ul>
<h3>Mục đích sử dụng:</h3>
<p>1. Xử lý đơn hàng</p>
<p>2. Chăm sóc khách hàng</p>
<p>3. Gửi thông tin khuyến mãi (nếu đồng ý)</p>
<h3>Cam kết bảo mật:</h3>
<p>- Không chia sẻ thông tin với bên thứ 3</p>
<p>- Sử dụng công nghệ mã hóa SSL</p>
<p>- Tuân thủ luật bảo vệ dữ liệu cá nhân</p>', 
'Chính sách bảo mật thông tin cá nhân khách hàng theo luật pháp Việt Nam', 
'1.0', '2024-08-01 00:00:00', 'PUBLISHED', TRUE, 1, 1);

-- Create upload_sessions table for chunked upload
CREATE TABLE upload_sessions (
    upload_id VARCHAR(36) PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    file_size BIGINT NOT NULL,
    file_hash VARCHAR(32) NOT NULL,
    total_chunks INT NOT NULL,
    uploaded_chunks TEXT,
    folder VARCHAR(100),
    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    final_file_path VARCHAR(500),
    final_file_url VARCHAR(500),
    temp_dir VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    completed_at DATETIME,
    expires_at DATETIME NOT NULL,
    created_by BIGINT,

    CONSTRAINT fk_upload_session_created_by FOREIGN KEY (created_by) REFERENCES accounts(id),

    INDEX idx_upload_session_status (status),
    INDEX idx_upload_session_hash (file_hash),
    INDEX idx_upload_session_expires (expires_at),
    INDEX idx_upload_session_created_by (created_by)
);

-- Add current_condition column to products table
ALTER TABLE products ADD COLUMN current_condition VARCHAR(500) AFTER is_featured;
