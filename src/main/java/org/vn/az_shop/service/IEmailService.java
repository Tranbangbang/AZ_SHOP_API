package org.vn.az_shop.service;

import org.vn.az_shop.model.Order;

public interface IEmailService {

    void sendForgotPasswordEmail(String toEmail, String resetToken);

    void sendSimpleEmail(String toEmail, String subject, String content);

    // Order related emails
    void sendNewOrderNotificationToAdmin(Order order);

    void sendOrderConfirmationToCustomer(Order order);

    void sendOrderApprovalToCustomer(Order order);

    void sendOrderRejectionToCustomer(Order order, String reason);

    void sendOrderStatusUpdateToCustomer(Order order, String oldStatus, String newStatus);
}
