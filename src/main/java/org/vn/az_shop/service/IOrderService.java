package org.vn.az_shop.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vn.az_shop.dto.request.AdminCreateOrderRequest;
import org.vn.az_shop.dto.request.CreateOrderRequest;
import org.vn.az_shop.dto.request.UpdateOrderRequest;
import org.vn.az_shop.dto.response.OrderResponse;
import org.vn.az_shop.model.Order;

import java.time.LocalDateTime;
import java.util.List;

public interface IOrderService {
    
    // Customer operations
    OrderResponse createOrder(CreateOrderRequest request);
    OrderResponse trackOrder(String orderNumber, String contact); // email hoặc phone
    OrderResponse cancelOrder(String orderNumber, String contact, String reason);
    
    // Admin operations
    Page<OrderResponse> getOrdersWithFilters(String keyword, Order.OrderStatus status, 
                                           LocalDateTime fromDate, LocalDateTime toDate, 
                                           Pageable pageable);
    OrderResponse getOrderById(Long orderId);
    OrderResponse getOrderByNumber(String orderNumber);
    
    // Order status management
    OrderResponse confirmOrder(Long orderId, String adminUsername);
    OrderResponse completeOrder(Long orderId, String adminUsername);
    OrderResponse processOrder(Long orderId, String adminUsername);
    OrderResponse shipOrder(Long orderId, String adminUsername, String trackingNumber);
    OrderResponse deliverOrder(Long orderId, String adminUsername);
    OrderResponse cancelOrderByAdmin(Long orderId, String adminUsername, String reason);
    
    // Statistics
    List<OrderResponse> getPendingOrders();
    Long getTodayOrderCount();
    Long getTotalOrderCount();
    
    // Email notifications
    void sendOrderConfirmationToCustomer(Long orderId);
    void sendNewOrderNotificationToAdmin(Long orderId);

    // Admin order management
    OrderResponse createOrderByAdmin(AdminCreateOrderRequest request, String adminUsername);
    OrderResponse updateOrderByAdmin(Long orderId, UpdateOrderRequest request, String adminUsername);
    void deleteOrderByAdmin(Long orderId, String adminUsername, String reason);
}
