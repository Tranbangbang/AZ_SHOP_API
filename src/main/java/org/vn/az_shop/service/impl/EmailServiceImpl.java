package org.vn.az_shop.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.vn.az_shop.model.Order;
import org.vn.az_shop.model.OrderItem;
import org.vn.az_shop.service.IEmailService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class EmailServiceImpl implements IEmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    @Value("${azshop.openAPi.server}")
    private String serverUrl;
    
    @Override
    public void sendForgotPasswordEmail(String toEmail, String resetToken) {
        try {
            String subject = "Az Shop - Đặt lại mật khẩu";
            String resetUrl = serverUrl + "/api/auth/reset-password?token=" + resetToken;
            
            String content = "Xin chào,\n\n" +
                    "Bạn đã yêu cầu đặt lại mật khẩu cho tài khoản Az Shop của mình.\n\n" +
                    "Vui lòng click vào link sau để đặt lại mật khẩu:\n" +
                    resetUrl + "\n\n" +
                    "Link này sẽ hết hạn sau 24 giờ.\n\n" +
                    "Nếu bạn không yêu cầu đặt lại mật khẩu, vui lòng bỏ qua email này.\n\n" +
                    "Trân trọng,\n" +
                    "Az Shop Team";
            
            sendSimpleEmail(toEmail, subject, content);
            log.info("Sent forgot password email to: {}", toEmail);
            
        } catch (Exception e) {
            log.error("Error sending forgot password email to: {}", toEmail, e);
            throw new RuntimeException("Không thể gửi email đặt lại mật khẩu", e);
        }
    }
    
    @Override
    public void sendSimpleEmail(String toEmail, String subject, String content) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("Az Shop <" + fromEmail + ">");
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(content);
            
            mailSender.send(message);
            log.info("Email sent successfully to: {}", toEmail);
            
        } catch (Exception e) {
            log.error("Error sending email to: {}", toEmail, e);
            throw new RuntimeException("Không thể gửi email", e);
        }
    }

    @Override
    public void sendNewOrderNotificationToAdmin(Order order) {
        try {
            log.info("Sending new order notification to admin for order: {}", order.getOrderNumber());


            String subject = "🔔 Đơn hàng mới #" + order.getOrderNumber();

            StringBuilder content = new StringBuilder();
            content.append("Có đơn hàng mới cần xử lý!\n\n");
            content.append("📋 THÔNG TIN ĐỚN HÀNG:\n");
            content.append("Mã đơn hàng: ").append(order.getOrderNumber()).append("\n");
            content.append("Thời gian: ").append(order.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
            content.append("Tổng tiền: ").append(formatCurrency(order.getTotalAmount())).append("\n\n");

            content.append("👤 THÔNG TIN KHÁCH HÀNG:\n");
            content.append("Họ tên: ").append(order.getCustomerName()).append("\n");
            content.append("Email: ").append(order.getCustomerEmail()).append("\n");
            content.append("Điện thoại: ").append(order.getCustomerPhone()).append("\n");
            content.append("Địa chỉ: ").append(order.getCustomerAddress()).append("\n");
            if (order.getNotes() != null && !order.getNotes().trim().isEmpty()) {
                content.append("Ghi chú: ").append(order.getNotes()).append("\n");
            }
            if (order.getOrderImage() != null && !order.getOrderImage().trim().isEmpty()) {
                content.append("Hình ảnh đơn hàng: ").append(order.getOrderImage()).append("\n");
            }
            content.append("\n");

            content.append("🛍️ SẢN PHẨM ĐẶT MUA:\n");
            for (OrderItem item : order.getOrderItems()) {
                content.append("- ").append(item.getProductName())
                       .append(" x").append(item.getQuantity())
                       .append(" = ").append(formatCurrency(item.getLineTotal())).append("\n");
            }
            content.append("\n");

            content.append("💰 CHI TIẾT THANH TOÁN:\n");
            content.append("Tiền hàng: ").append(formatCurrency(order.getSubtotal())).append("\n");
            content.append("Phí ship: ").append(formatCurrency(order.getShippingFee())).append("\n");
            if (order.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
                content.append("Giảm giá: -").append(formatCurrency(order.getDiscountAmount())).append("\n");
            }
            content.append("TỔNG CỘNG: ").append(formatCurrency(order.getTotalAmount())).append("\n");
            content.append("Thanh toán: ").append(order.getPaymentMethod().getDisplayName()).append("\n\n");

            content.append("🔗 LINK QUẢN LÝ:\n");
            content.append("Xem chi tiết: ").append(serverUrl).append("/admin/orders/").append(order.getId()).append("\n\n");
            content.append("Vui lòng xác nhận đơn hàng trong admin panel.\n\n");
            content.append("Az Shop Team");

            sendSimpleEmail(fromEmail, subject, content.toString());
            log.info("Admin notification sent successfully for order: {}", order.getOrderNumber());

        } catch (Exception e) {
            log.error("Error sending admin notification for order: {}", order.getOrderNumber(), e);
            throw new RuntimeException("Lỗi gửi thông báo cho admin", e);
        }
    }

    @Override
    public void sendOrderConfirmationToCustomer(Order order) {
        // Deprecated - Use sendOrderApprovalToCustomer instead
        sendOrderApprovalToCustomer(order);
    }

    @Override
    public void sendOrderApprovalToCustomer(Order order) {
        try {
            log.info("Sending order approval to customer for order: {}", order.getOrderNumber());

            String subject = "✅ Đơn hàng #" + order.getOrderNumber() + " đã được phê duyệt - Az Shop";

            StringBuilder content = new StringBuilder();
            content.append("Xin chào ").append(order.getCustomerName()).append(",\n\n");
            content.append("Cảm ơn bạn đã đặt hàng tại Az Shop!\n");
            content.append("Đơn hàng của bạn đã được phê duyệt và sẽ được xử lý trong thời gian sớm nhất.\n\n");

            content.append("📋 THÔNG TIN ĐỚN HÀNG:\n");
            content.append("Mã đơn hàng: ").append(order.getOrderNumber()).append("\n");
            content.append("Ngày đặt: ").append(order.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
            content.append("Trạng thái: ").append(order.getOrderStatus().getDisplayName()).append("\n");
            content.append("Dự kiến giao hàng: ").append(order.getEstimatedDeliveryDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("\n\n");

            content.append("🛍️ SẢN PHẨM ĐẶT MUA:\n");
            for (OrderItem item : order.getOrderItems()) {
                content.append("- ").append(item.getProductName())
                       .append(" x").append(item.getQuantity())
                       .append(" = ").append(formatCurrency(item.getLineTotal())).append("\n");
            }
            content.append("\n");

            content.append("💰 TỔNG THANH TOÁN: ").append(formatCurrency(order.getTotalAmount())).append("\n");
            content.append("Phương thức: ").append(order.getPaymentMethod().getDisplayName()).append("\n\n");

            content.append("📍 ĐỊA CHỈ GIAO HÀNG:\n");
            content.append(order.getCustomerAddress()).append("\n\n");

            content.append("🔗 TRA CỨU ĐỚN HÀNG:\n");
            content.append("Link: ").append(serverUrl).append("/track-order?orderNumber=").append(order.getOrderNumber()).append("\n\n");

            content.append("📞 LIÊN HỆ HỖ TRỢ:\n");
            content.append("Email: support@azshop168.vn\n");
            content.append("Hotline: 1900-xxxx\n\n");

            content.append("Cảm ơn bạn đã tin tưởng Az Shop!\n\n");
            content.append("Trân trọng,\n");
            content.append("Az Shop Team");

            sendSimpleEmail(order.getCustomerEmail(), subject, content.toString());
            log.info("Customer approval sent successfully for order: {}", order.getOrderNumber());

        } catch (Exception e) {
            log.error("Error sending customer approval for order: {}", order.getOrderNumber(), e);
            throw new RuntimeException("Lỗi gửi email phê duyệt", e);
        }
    }

    @Override
    public void sendOrderRejectionToCustomer(Order order, String reason) {
        try {
            log.info("Sending order rejection to customer for order: {}", order.getOrderNumber());

            String subject = "❌ Đơn hàng #" + order.getOrderNumber() + " bị từ chối - Az Shop";

            StringBuilder content = new StringBuilder();
            content.append("Xin chào ").append(order.getCustomerName()).append(",\n\n");
            content.append("Chúng tôi rất tiếc phải thông báo rằng đơn hàng #").append(order.getOrderNumber()).append(" của bạn đã bị từ chối.\n\n");

            if (reason != null && !reason.trim().isEmpty()) {
                content.append("📝 LÝ DO TỪ CHỐI:\n");
                content.append(reason).append("\n\n");
            }

            content.append("📋 THÔNG TIN ĐƠN HÀNG:\n");
            content.append("Mã đơn hàng: ").append(order.getOrderNumber()).append("\n");
            content.append("Ngày đặt: ").append(order.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
            content.append("Tổng tiền: ").append(formatCurrency(order.getTotalAmount())).append("\n\n");

            content.append("🛍️ SẢN PHẨM ĐẶT MUA:\n");
            for (OrderItem item : order.getOrderItems()) {
                content.append("- ").append(item.getProductName())
                       .append(" x").append(item.getQuantity())
                       .append(" = ").append(formatCurrency(item.getLineTotal())).append("\n");
            }
            content.append("\n");

            content.append("📞 LIÊN HỆ HỖ TRỢ:\n");
            content.append("Nếu bạn có thắc mắc, vui lòng liên hệ:\n");
            content.append("Email: support@azshop168.vn\n");
            content.append("Hotline: 1900-xxxx\n\n");

            content.append("Chúng tôi xin lỗi vì sự bất tiện này và hy vọng được phục vụ bạn trong tương lai.\n\n");
            content.append("Trân trọng,\n");
            content.append("Az Shop Team");

            sendSimpleEmail(order.getCustomerEmail(), subject, content.toString());
            log.info("Customer rejection sent successfully for order: {}", order.getOrderNumber());

        } catch (Exception e) {
            log.error("Error sending customer rejection for order: {}", order.getOrderNumber(), e);
            throw new RuntimeException("Lỗi gửi email từ chối", e);
        }
    }

    @Override
    public void sendOrderStatusUpdateToCustomer(Order order, String oldStatus, String newStatus) {
        try {
            log.info("Sending status update to customer for order: {} ({} -> {})",
                    order.getOrderNumber(), oldStatus, newStatus);

            String subject = "📦 Cập nhật đơn hàng #" + order.getOrderNumber() + " - Az Shop";

            StringBuilder content = new StringBuilder();
            content.append("Xin chào ").append(order.getCustomerName()).append(",\n\n");
            content.append("Đơn hàng #").append(order.getOrderNumber()).append(" của bạn có cập nhật mới:\n\n");

            content.append("📋 TRẠNG THÁI MỚI: ").append(order.getOrderStatus().getDisplayName()).append("\n");
            content.append("Thời gian: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n\n");

            // Thông báo tùy theo status
            switch (order.getOrderStatus()) {
                case PENDING:
                    content.append("✅ Đơn hàng đã được xác nhận và sẽ được xử lý trong thời gian sớm nhất.\n");
                    break;
                case APPROVED:
                    content.append("📦 Đơn hàng đang được chuẩn bị và đóng gói.\n");
                    break;

                case CANCELLED:
                    content.append("❌ Đơn hàng đã bị hủy.\n");
                    break;
            }

            content.append("\n🔗 Tra cứu chi tiết: ").append(serverUrl).append("/track-order?orderNumber=").append(order.getOrderNumber()).append("\n\n");
            content.append("Cảm ơn bạn!\n");
            content.append("Az Shop Team");

            sendSimpleEmail(order.getCustomerEmail(), subject, content.toString());
            log.info("Status update email sent successfully for order: {}", order.getOrderNumber());

        } catch (Exception e) {
            log.error("Error sending status update email for order: {}", order.getOrderNumber(), e);
            // Không throw exception để không ảnh hưởng business logic
        }
    }

    // Helper method format currency
    private String formatCurrency(BigDecimal amount) {
        if (amount == null) return "0đ";
        return String.format("%,.0fđ", amount);
    }
}
