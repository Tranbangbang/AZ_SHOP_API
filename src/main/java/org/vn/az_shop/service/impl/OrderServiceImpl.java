package org.vn.az_shop.service.impl;

import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.vn.az_shop.dto.request.AdminCreateOrderRequest;
import org.vn.az_shop.dto.request.CreateOrderRequest;
import org.vn.az_shop.dto.request.UpdateOrderRequest;
import org.vn.az_shop.dto.response.OrderResponse;
import org.vn.az_shop.exception.ResourceNotFoundException;
import org.vn.az_shop.model.*;
import org.vn.az_shop.repository.*;
import org.vn.az_shop.service.IEmailService;
import org.vn.az_shop.service.IOrderService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class OrderServiceImpl implements IOrderService {

    @Autowired
    private IOrderRepository orderRepository;
    
    @Autowired
    private IOrderItemRepository orderItemRepository;
    
    @Autowired
    private IOrderStatusHistoryRepository orderStatusHistoryRepository;
    
    @Autowired
    private IProductRepository productRepository;
    
    @Autowired
    private IEmailService emailService;

    @Override
    public OrderResponse createOrder(CreateOrderRequest request) {
        try {
            log.info("Creating order for customer: {}", request.getCustomerEmail());

            // 1. Validate và load products
            List<Product> products = validateAndLoadProducts(request.getItems());
            
            // 2. Calculate order totals
            OrderCalculation calculation = calculateOrderTotals(request.getItems(), products);
            
            // 3. Generate order number
            String orderNumber = generateOrderNumber();
            
            // 4. Create order entity
            Order order = Order.builder()
                .orderNumber(orderNumber)
                .customerName(request.getCustomerName())
                .customerEmail(request.getCustomerEmail())
                .customerPhone(request.getCustomerPhone())
                .customerAddress(request.getCustomerAddress())
                .notes(request.getNotes())
                .orderImage(request.getOrderImage())
                .paymentMethod(request.getPaymentMethod())
                .shippingMethod(request.getShippingMethod() != null ? request.getShippingMethod() : "STANDARD")
                .subtotal(calculation.getSubtotal())
                .shippingFee(calculation.getShippingFee())
                .discountAmount(calculation.getDiscountAmount())
                .totalAmount(calculation.getTotalAmount())
                .estimatedDeliveryDate(calculateEstimatedDelivery())
                .build();

            // 5. Create order items
            List<OrderItem> orderItems = createOrderItems(order, request.getItems(), products);
            order.setOrderItems(orderItems);

            for (OrderItem orderItem : orderItems) {
                Product product = productRepository.findById(orderItem.getProductId())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với ID: " + orderItem.getProductId()));

                // Đặt trạng thái sản phẩm là PENDING khi tạo đơn hàng
                product.setStatus(Product.ProductStatus.OUT_OF_STOCK);
                productRepository.save(product);
            }

            // 6. Save order
            Order savedOrder = orderRepository.save(order);

            // Cập nhật trạng thái sản phẩm trong tất cả OrderItem
            for (OrderItem orderItem : savedOrder.getOrderItems()) {
                // Lấy thông tin sản phẩm từ productId
                Product product = productRepository.findById(orderItem.getProductId())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với ID: " + orderItem.getProductId()));

                // Cập nhật trạng thái sản phẩm tương ứng với trạng thái đơn hàng
                product.setStatus(Product.ProductStatus.INACTIVE);
                productRepository.save(product);
            }



            // 7. Create initial status history
            OrderStatusHistory initialHistory = OrderStatusHistory.create(
                savedOrder, null, "PENDING", "Đơn hàng được tạo", "CUSTOMER");
            orderStatusHistoryRepository.save(initialHistory);

            log.info("Order created successfully: {}", orderNumber);

            // 8. Send notifications
            try {
                sendNewOrderNotificationToAdmin(savedOrder.getId());
                log.info("Admin notification sent for order: {}", orderNumber);
            } catch (Exception e) {
                log.error("Failed to send admin notification for order: {}", orderNumber, e);
                // Không throw exception để không ảnh hưởng order creation
            }

            return convertToOrderResponse(savedOrder);

        } catch (Exception e) {
            log.error("Error creating order", e);
            throw new RuntimeException("Đã xảy ra lỗi khi tạo đơn hàng: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse trackOrder(String orderNumber, String contact) {
        try {
            log.info("Tracking order: {} for contact: {}", orderNumber, contact);
            
            Order order = orderRepository.findByOrderNumberAndCustomerContact(orderNumber, contact)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));
            
            return convertToOrderResponse(order);
            
        } catch (Exception e) {
            log.error("Error tracking order", e);
            throw new RuntimeException("Đã xảy ra lỗi khi tra cứu đơn hàng: " + e.getMessage());
        }
    }

    @Override
    public OrderResponse cancelOrder(String orderNumber, String contact, String reason) {
        try {
            log.info("Customer cancelling order: {} for contact: {}", orderNumber, contact);
            
            Order order = orderRepository.findCancellableOrder(orderNumber, contact)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng hoặc đơn hàng không thể hủy"));
            
            // Update status
            Order.OrderStatus oldStatus = order.getOrderStatus();
            order.setOrderStatus(Order.OrderStatus.CANCELLED);
            
            Order savedOrder = orderRepository.save(order);
            
            // Create status history
            OrderStatusHistory history = OrderStatusHistory.create(
                savedOrder, oldStatus.name(), "CANCELLED", reason, "CUSTOMER");
            orderStatusHistoryRepository.save(history);
            
            log.info("Order cancelled by customer: {}", orderNumber);
            
            return convertToOrderResponse(savedOrder);
            
        } catch (Exception e) {
            log.error("Error cancelling order", e);
            throw new RuntimeException("Đã xảy ra lỗi khi hủy đơn hàng: " + e.getMessage());
        }
    }

    // Helper methods
    private List<Product> validateAndLoadProducts(List<CreateOrderRequest.CreateOrderItemRequest> items) {
        List<Product> products = new ArrayList<>();

        for (CreateOrderRequest.CreateOrderItemRequest item : items) {
            Product product = productRepository.findById(item.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm ID: " + item.getProductId()));

            if (product.getStatus() != Product.ProductStatus.ACTIVE) {
                throw new RuntimeException("Sản phẩm '" + product.getName() + "' không còn bán");
            }

            products.add(product);
        }

        return products;
    }

    private OrderCalculation calculateOrderTotals(List<CreateOrderRequest.CreateOrderItemRequest> items, List<Product> products) {
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;

        for (int i = 0; i < items.size(); i++) {
            CreateOrderRequest.CreateOrderItemRequest item = items.get(i);
            Product product = products.get(i);

            BigDecimal finalPrice = product.getFinalPrice();
            BigDecimal lineTotal = finalPrice.multiply(BigDecimal.valueOf(item.getQuantity()));

            subtotal = subtotal.add(lineTotal);

            // Cộng dồn discount
            if (product.getDiscountAmount() != null) {
                totalDiscount = totalDiscount.add(product.getDiscountAmount().multiply(BigDecimal.valueOf(item.getQuantity())));
            }
        }

        BigDecimal shippingFee = calculateShippingFee(subtotal);
        BigDecimal totalAmount = subtotal.add(shippingFee);

        return OrderCalculation.builder()
                .subtotal(subtotal)
                .shippingFee(shippingFee)
                .discountAmount(totalDiscount)
                .totalAmount(totalAmount)
                .build();
    }


    private BigDecimal calculateShippingFee(BigDecimal subtotal) {
        // Logic tính phí ship - có thể customize
        if (subtotal.compareTo(BigDecimal.valueOf(500000)) >= 0) {
            return BigDecimal.ZERO; // Free ship cho đơn >= 500k
        }
        return BigDecimal.valueOf(30000); // Phí ship cố định 30k
    }

    private String generateOrderNumber() {
        String datePrefix = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        Long dailyCount = orderRepository.countByCreatedAtBetween(
            LocalDateTime.now().withHour(0).withMinute(0).withSecond(0),
            LocalDateTime.now().withHour(23).withMinute(59).withSecond(59)
        );
        return String.format("ORD-%s-%03d", datePrefix, dailyCount + 1);
    }

    private LocalDateTime calculateEstimatedDelivery() {
        // Ước tính giao hàng sau 3-5 ngày
        return LocalDateTime.now().plusDays(4);
    }

    private List<OrderItem> createOrderItems(Order order, List<CreateOrderRequest.CreateOrderItemRequest> itemRequests, List<Product> products) {
        List<OrderItem> orderItems = new ArrayList<>();

        for (int i = 0; i < itemRequests.size(); i++) {
            CreateOrderRequest.CreateOrderItemRequest itemRequest = itemRequests.get(i);
            Product product = products.get(i);

            OrderItem orderItem = OrderItem.builder()
                .order(order)
                .quantity(itemRequest.getQuantity())
                .build();

            // Set snapshot data từ product (bao gồm cả productId)
            orderItem.setSnapshotFromProduct(product);

            orderItems.add(orderItem);
        }

        return orderItems;
    }

    // Admin operations
    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrdersWithFilters(String keyword, Order.OrderStatus status,
                                                   LocalDateTime fromDate, LocalDateTime toDate,
                                                   Pageable pageable) {
        Page<Order> orders = orderRepository.findOrdersWithFilters(keyword, status, fromDate, toDate, pageable);
        return orders.map(this::convertToOrderResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));
        return convertToOrderResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderByNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));
        return convertToOrderResponse(order);
    }

    @Override
    public OrderResponse confirmOrder(Long orderId, String adminUsername) {
        try {
            log.info("Admin {} confirming order ID: {}", adminUsername, orderId);

            Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));

            if (order.getOrderStatus() != Order.OrderStatus.PENDING) {
                throw new RuntimeException("Chỉ có thể phê duyệt đơn hàng ở trạng thái PENDING");
            }

            // Update status
            Order.OrderStatus oldStatus = order.getOrderStatus();
            order.setOrderStatus(Order.OrderStatus.APPROVED);

            Order savedOrder = orderRepository.save(order);
            // Cập nhật trạng thái sản phẩm trong đơn hàng

            // Cập nhật trạng thái sản phẩm trong tất cả OrderItem
            for (OrderItem orderItem : savedOrder.getOrderItems()) {
                // Lấy thông tin sản phẩm từ productId
                Product product = productRepository.findById(orderItem.getProductId())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với ID: " + orderItem.getProductId()));

                // Cập nhật trạng thái sản phẩm tương ứng với trạng thái đơn hàng
                product.setStatus(Product.ProductStatus.INACTIVE);
                productRepository.save(product);
            }

            // Create status history
            OrderStatusHistory history = OrderStatusHistory.create(
                savedOrder, oldStatus.name(), "APPROVED", "Đơn hàng được phê duyệt bởi admin", adminUsername);
            orderStatusHistoryRepository.save(history);



            // Send approval email to customer
            try {
                emailService.sendOrderApprovalToCustomer(savedOrder);
                log.info("Customer approval email sent for order: {}", order.getOrderNumber());
            } catch (Exception e) {
                log.error("Failed to send customer approval email", e);
            }

            log.info("Order approved successfully: {}", order.getOrderNumber());
            return convertToOrderResponse(savedOrder);

        } catch (Exception e) {
            log.error("Error approving order", e);
            throw new RuntimeException("Đã xảy ra lỗi khi phê duyệt đơn hàng: " + e.getMessage());
        }
    }

    @Override
    public OrderResponse completeOrder(Long orderId, String adminUsername) {
        try {
            log.info("Admin {} confirming order ID: {}", adminUsername, orderId);

            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));

            if (order.getOrderStatus() != Order.OrderStatus.APPROVED) {
                throw new RuntimeException("Chỉ có xác nhạna hoan thành khi đơn hàng ở trạng thái APPROVED");
            }

            // Update status
            Order.OrderStatus oldStatus = order.getOrderStatus();
            order.setOrderStatus(Order.OrderStatus.COMPLETED);

            Order savedOrder = orderRepository.save(order);

            // Cập nhật trạng thái sản phẩm trong tất cả OrderItem
            for (OrderItem orderItem : savedOrder.getOrderItems()) {
                // Lấy thông tin sản phẩm từ productId
                Product product = productRepository.findById(orderItem.getProductId())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với ID: " + orderItem.getProductId()));

                // Cập nhật trạng thái sản phẩm tương ứng với trạng thái đơn hàng
                product.setStatus(Product.ProductStatus.INACTIVE);
                productRepository.save(product);
            }



            // Create status history
            OrderStatusHistory history = OrderStatusHistory.create(
                    savedOrder, oldStatus.name(), "COMPLETED", "Đơn hàng được hoan thanh bởi admin", adminUsername);
            orderStatusHistoryRepository.save(history);

            // Send approval email to customer
//            try {
//                emailService.sendOrderApprovalToCustomer(savedOrder);
//                log.info("Customer approval email sent for order: {}", order.getOrderNumber());
//            } catch (Exception e) {
//                log.error("Failed to send customer approval email", e);
//            }

           // log.info("Order approved successfully: {}", order.getOrderNumber());
            return convertToOrderResponse(savedOrder);

        } catch (Exception e) {
            log.error("Error completed order", e);
            throw new RuntimeException("Đã xảy ra lỗi khi phê duyệt đơn hàng: " + e.getMessage());
        }
    }

    @Override
    public OrderResponse processOrder(Long orderId, String adminUsername) {
        return null;
    }

    @Override
    public OrderResponse shipOrder(Long orderId, String adminUsername, String trackingNumber) {
        return null;
    }

    @Override
    public OrderResponse deliverOrder(Long orderId, String adminUsername) {
        return null;
    }

    // New method: Reject Order
    public OrderResponse rejectOrder(Long orderId, String adminUsername, String reason) {
        try {
            log.info("Admin {} rejecting order ID: {} with reason: {}", adminUsername, orderId, reason);

            Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));


            // Update status
            Order.OrderStatus oldStatus = order.getOrderStatus();
            order.setOrderStatus(Order.OrderStatus.REJECTED);

            Order savedOrder = orderRepository.save(order);

            // Cập nhật trạng thái sản phẩm trong tất cả OrderItem
            for (OrderItem orderItem : savedOrder.getOrderItems()) {
                // Lấy thông tin sản phẩm từ productId
                Product product = productRepository.findById(orderItem.getProductId())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với ID: " + orderItem.getProductId()));

                // Cập nhật trạng thái sản phẩm tương ứng với trạng thái đơn hàng
                product.setStatus(Product.ProductStatus.ACTIVE);
                productRepository.save(product);
            }


            // Create status history
            String notes = reason != null ? reason : "Đơn hàng bị từ chối";
            OrderStatusHistory history = OrderStatusHistory.create(
                savedOrder, oldStatus.name(), "REJECTED", notes, adminUsername);
            orderStatusHistoryRepository.save(history);

            // Send rejection email to customer
            try {
                emailService.sendOrderRejectionToCustomer(savedOrder, reason);
                log.info("Customer rejection email sent for order: {}", order.getOrderNumber());
            } catch (Exception e) {
                log.error("Failed to send customer rejection email", e);
            }

            log.info("Order rejected successfully: {}", order.getOrderNumber());
            return convertToOrderResponse(savedOrder);

        } catch (Exception e) {
            log.error("Error rejecting order", e);
            throw new RuntimeException("Đã xảy ra lỗi khi từ chối đơn hàng: " + e.getMessage());
        }
    }


    @Override
    public OrderResponse cancelOrderByAdmin(Long orderId, String adminUsername, String reason) {
        try {
            log.info("Admin {} cancelling order ID: {} with reason: {}", adminUsername, orderId, reason);

            Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));

            if (order.getOrderStatus() == Order.OrderStatus.APPROVED) {
                throw new RuntimeException("Không thể hủy đơn hàng đã giao thành công");
            }

            if (order.getOrderStatus() == Order.OrderStatus.CANCELLED) {
                throw new RuntimeException("Đơn hàng đã được hủy trước đó");
            }

            // Update status
            Order.OrderStatus oldStatus = order.getOrderStatus();
            order.setOrderStatus(Order.OrderStatus.CANCELLED);

            Order savedOrder = orderRepository.save(order);

            // Create status history
            String notes = reason != null ? reason : "Đơn hàng bị hủy bởi admin";
            OrderStatusHistory history = OrderStatusHistory.create(
                savedOrder, oldStatus.name(), "CANCELLED", notes, adminUsername);
            orderStatusHistoryRepository.save(history);

            // Send status update email to customer
            try {
                emailService.sendOrderStatusUpdateToCustomer(savedOrder, oldStatus.name(), "CANCELLED");
            } catch (Exception e) {
                log.error("Failed to send status update email", e);
            }

            log.info("Order cancelled by admin: {}", order.getOrderNumber());
            return convertToOrderResponse(savedOrder);

        } catch (Exception e) {
            log.error("Error cancelling order by admin", e);
            throw new RuntimeException("Đã xảy ra lỗi khi hủy đơn hàng: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getPendingOrders() {
        List<Order> orders = orderRepository.findPendingOrders();
        return orders.stream()
            .map(this::convertToOrderResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Long getTodayOrderCount() {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfDay = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        return orderRepository.countByCreatedAtBetween(startOfDay, endOfDay);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getTotalOrderCount() {
        return orderRepository.count();
    }

    @Override
    public void sendNewOrderNotificationToAdmin(Long orderId) {
        try {
            Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));

            // Gửi email thông báo cho admin
            emailService.sendNewOrderNotificationToAdmin(order);

        } catch (Exception e) {
            log.error("Error sending admin notification for order: {}", orderId, e);
            throw new RuntimeException("Lỗi gửi thông báo cho admin: " + e.getMessage());
        }
    }

    @Override
    public void sendOrderConfirmationToCustomer(Long orderId) {
        try {
            Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));

            // Gửi email xác nhận cho khách hàng
            emailService.sendOrderConfirmationToCustomer(order);

        } catch (Exception e) {
            log.error("Error sending customer confirmation for order: {}", orderId, e);
            throw new RuntimeException("Lỗi gửi email xác nhận: " + e.getMessage());
        }
    }

    // Helper method để convert entity sang response
    private OrderResponse convertToOrderResponse(Order order) {
        // Convert order items
        List<OrderResponse.OrderItemResponse> itemResponses = order.getOrderItems().stream()
            .map(this::convertToOrderItemResponse)
            .collect(Collectors.toList());

        // Convert status history
        List<OrderResponse.OrderStatusHistoryResponse> historyResponses = order.getStatusHistory().stream()
            .map(this::convertToOrderStatusHistoryResponse)
            .collect(Collectors.toList());

        // Calculate computed fields
        int totalItems = order.getOrderItems().size();
        int totalQuantity = order.getOrderItems().stream()
            .mapToInt(OrderItem::getQuantity)
            .sum();

        boolean canCancel = order.getOrderStatus() == Order.OrderStatus.PENDING ||
                           order.getOrderStatus() == Order.OrderStatus.CANCELLED ||
                           order.getOrderStatus() == Order.OrderStatus.REJECTED;

        return OrderResponse.builder()
            .id(order.getId())
            .orderNumber(order.getOrderNumber())
            .orderStatus(order.getOrderStatus())
            .orderStatusDisplayName(order.getOrderStatus().getDisplayName())
            .customerName(order.getCustomerName())
            .customerEmail(order.getCustomerEmail())
            .customerPhone(order.getCustomerPhone())
            .customerAddress(order.getCustomerAddress())
            .notes(order.getNotes())
            .orderImage(order.getOrderImage())
            .subtotal(order.getSubtotal())
            .shippingFee(order.getShippingFee())
            .discountAmount(order.getDiscountAmount())
            .totalAmount(order.getTotalAmount())
            .paymentMethod(order.getPaymentMethod())
            .paymentMethodDisplayName(order.getPaymentMethod().getDisplayName())
            .paymentStatus(order.getPaymentStatus())
            .paymentStatusDisplayName(order.getPaymentStatus().getDisplayName())
            .shippingMethod(order.getShippingMethod())
            .createdAt(order.getCreatedAt())
            .updatedAt(order.getUpdatedAt())
            .estimatedDeliveryDate(order.getEstimatedDeliveryDate())
            .actualDeliveryDate(order.getActualDeliveryDate())
            .items(itemResponses)
            .statusHistory(historyResponses)
            .totalItems(totalItems)
            .totalQuantity(totalQuantity)
            .canCancel(canCancel)
            .build();
    }

    private OrderResponse.OrderItemResponse convertToOrderItemResponse(OrderItem item) {
        return OrderResponse.OrderItemResponse.builder()
            .id(item.getId())
            .productId(item.getProductId()) // Sử dụng productId field
            .productName(item.getProductName())
            .productSerialNumber(item.getProductSerialNumber())
            .productImage(item.getProductImage())
            .productDescription(item.getProductDescription())
            .unitPrice(item.getUnitPrice())
            .discountAmount(item.getDiscountAmount())
            .discountPercent(item.getDiscountPercent())
            .finalUnitPrice(item.getFinalUnitPrice())
            .quantity(item.getQuantity())
            .lineTotal(item.getLineTotal())
            .createdAt(item.getCreatedAt())
            .build();
    }

    private OrderResponse.OrderStatusHistoryResponse convertToOrderStatusHistoryResponse(OrderStatusHistory history) {
        return OrderResponse.OrderStatusHistoryResponse.builder()
            .id(history.getId())
            .oldStatus(history.getOldStatus())
            .newStatus(history.getNewStatus())
            .notes(history.getNotes())
            .changedBy(history.getChangedBy())
            .createdAt(history.getCreatedAt())
            .build();
    }

    // ==================== ADMIN ORDER MANAGEMENT ====================

    @Override
    @Transactional
    public OrderResponse createOrderByAdmin(AdminCreateOrderRequest request, String adminUsername) {
        try {
            log.info("Admin {} creating order for customer: {}", adminUsername, request.getCustomerEmail());

            // Validate products and calculate subtotal
            BigDecimal subtotal = BigDecimal.ZERO;
            List<OrderItem> orderItems = new ArrayList<>();

            for (AdminCreateOrderRequest.AdminOrderItemRequest itemRequest : request.getItems()) {
                Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm ID: " + itemRequest.getProductId()));

                if (product.getStatus() != Product.ProductStatus.ACTIVE && product.getStatus() != Product.ProductStatus.DELETED) {
                    throw new RuntimeException("Sản phẩm " + product.getName() + " không khả dụng");
                }

                // Create OrderItem and set snapshot data from product
                OrderItem orderItem = OrderItem.builder()
                    .quantity(itemRequest.getQuantity())
                    .build();

                // Set all product snapshot data including final_unit_price
                orderItem.setSnapshotFromProduct(product);



                // Recalculate line total after potential price override
                orderItem.calculateLineTotal();
                subtotal = subtotal.add(orderItem.getLineTotal());

                orderItems.add(orderItem);
            }

            // Calculate shipping fee based on subtotal and shipping method
            BigDecimal shippingFee = calculateShippingFeeForAdmin(subtotal, request.getShippingMethod());
            BigDecimal totalAmount = subtotal.add(shippingFee);

            // Create order
            Order order = Order.builder()
                .orderNumber(generateOrderNumber())
                .customerName(request.getCustomerName())
                .customerEmail(request.getCustomerEmail())
                .customerPhone(request.getCustomerPhone())
                .customerAddress(request.getCustomerAddress())
                .notes(request.getNotes())
                .orderImage(request.getOrderImage())
                .orderStatus(request.getOrderStatus())
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(Order.PaymentStatus.PENDING)
                .shippingMethod(request.getShippingMethod())
                .subtotal(subtotal)
                .shippingFee(shippingFee)
                .totalAmount(totalAmount)
                .build();

            Order savedOrder = orderRepository.save(order);

            // Save order items
            for (OrderItem item : orderItems) {
                item.setOrder(savedOrder);
                orderItemRepository.save(item);
            }

            // Create status history
            OrderStatusHistory history = OrderStatusHistory.create(
                savedOrder, null, savedOrder.getOrderStatus().name(),
                "Đơn hàng được tạo bởi admin: " + adminUsername, adminUsername);
            orderStatusHistoryRepository.save(history);

            log.info("Order created by admin successfully: {}", savedOrder.getOrderNumber());
            return convertToOrderResponse(savedOrder);

        } catch (Exception e) {
            log.error("Error creating order by admin", e);
            throw new RuntimeException("Đã xảy ra lỗi khi tạo đơn hàng: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public OrderResponse updateOrderByAdmin(Long orderId, UpdateOrderRequest request, String adminUsername) {
        try {
            log.info("Admin {} updating order ID: {}", adminUsername, orderId);

            Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));

            // Store old status for history
            Order.OrderStatus oldStatus = order.getOrderStatus();

            // Update customer info
            order.setCustomerName(request.getCustomerName());
            order.setCustomerEmail(request.getCustomerEmail());
            order.setCustomerPhone(request.getCustomerPhone());
            order.setCustomerAddress(request.getCustomerAddress());
            order.setNotes(request.getNotes());
            order.setOrderImage(request.getOrderImage());

            // Update payment and shipping methods
            if (request.getPaymentMethod() != null) {
                order.setPaymentMethod(request.getPaymentMethod());
            }
            if (request.getShippingMethod() != null) {
                order.setShippingMethod(request.getShippingMethod());
            }
            if (request.getOrderStatus() != null) {
                order.setOrderStatus(request.getOrderStatus());
            }

            // Update order items
            if (request.getItems() != null && !request.getItems().isEmpty()) {
                updateOrderItems(order, request.getItems());
            }

            // Recalculate totals
            recalculateOrderTotals(order);

            Order savedOrder = orderRepository.save(order);

            // Create status history if status changed
            if (oldStatus != savedOrder.getOrderStatus()) {
                OrderStatusHistory history = OrderStatusHistory.create(
                    savedOrder, oldStatus.name(), savedOrder.getOrderStatus().name(),
                    "Đơn hàng được cập nhật bởi admin: " + adminUsername, adminUsername);
                orderStatusHistoryRepository.save(history);
            }

            log.info("Order updated successfully: {}", savedOrder.getOrderNumber());
            return convertToOrderResponse(savedOrder);

        } catch (Exception e) {
            log.error("Error updating order by admin", e);
            throw new RuntimeException("Đã xảy ra lỗi khi cập nhật đơn hàng: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteOrderByAdmin(Long orderId, String adminUsername, String reason) {
        try {
            log.info("Admin {} deleting order ID: {} with reason: {}", adminUsername, orderId, reason);

            Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));

            // Log deletion for audit
            log.warn("ORDER DELETION - Admin: {}, Order: {}, Customer: {}, Total: {}, Reason: {}",
                adminUsername, order.getOrderNumber(), order.getCustomerEmail(),
                order.getTotalAmount(), reason);

            // Delete order items first (cascade should handle this, but explicit is safer)
            orderItemRepository.deleteByOrderId(orderId);

            // Delete status history
            orderStatusHistoryRepository.deleteByOrderId(orderId);

            // Delete the order
            orderRepository.deleteById(orderId);

            log.info("Order deleted successfully: {}", order.getOrderNumber());

        } catch (Exception e) {
            log.error("Error deleting order by admin", e);
            throw new RuntimeException("Đã xảy ra lỗi khi xóa đơn hàng: " + e.getMessage());
        }
    }

    // Helper method for shipping fee calculation
    private BigDecimal calculateShippingFeeForAdmin(BigDecimal subtotal, String shippingMethod) {
        // Free ship cho đơn >= 500k
        if (subtotal.compareTo(BigDecimal.valueOf(500000)) >= 0) {
            return BigDecimal.ZERO;
        }

        // Phí ship theo phương thức
        if ("EXPRESS".equals(shippingMethod)) {
            return BigDecimal.valueOf(50000);
        }
        return BigDecimal.valueOf(30000); // STANDARD
    }

    // Helper methods for order update
    private void updateOrderItems(Order order, List<UpdateOrderRequest.OrderItemRequest> itemRequests) {
        // Delete items marked for deletion
        itemRequests.stream()
            .filter(item -> item.getToDelete() != null && item.getToDelete())
            .forEach(item -> {
                if (item.getId() != null) {
                    orderItemRepository.deleteById(item.getId());
                }
            });

        // Update or create items
        for (UpdateOrderRequest.OrderItemRequest itemRequest : itemRequests) {
            if (itemRequest.getToDelete() != null && itemRequest.getToDelete()) {
                continue; // Skip deleted items
            }

            if (itemRequest.getId() != null) {
                // Update existing item
                OrderItem existingItem = orderItemRepository.findById(itemRequest.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy order item"));

                updateOrderItem(existingItem, itemRequest);
                orderItemRepository.save(existingItem);
            } else {
                // Create new item
                OrderItem newItem = createNewOrderItem(order, itemRequest);
                orderItemRepository.save(newItem);
            }
        }
    }

    private void updateOrderItem(OrderItem orderItem, UpdateOrderRequest.OrderItemRequest request) {
        if (request.getQuantity() != null) {
            orderItem.setQuantity(request.getQuantity());
        }

        if (request.getCustomPrice() != null) {
            orderItem.setUnitPrice(BigDecimal.valueOf(request.getCustomPrice()));
        }

        // Recalculate line total
        orderItem.setLineTotal(orderItem.getUnitPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity())));
    }

    private OrderItem createNewOrderItem(Order order, UpdateOrderRequest.OrderItemRequest request) {
        Product product = productRepository.findById(request.getProductId())
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm"));

        BigDecimal unitPrice = request.getCustomPrice() != null
            ? BigDecimal.valueOf(request.getCustomPrice())
            : product.getSellingPrice();

        return OrderItem.builder()
            .order(order)
            .productId(product.getId())
            .productName(product.getName())
            .productImage(product.getImages() != null && !product.getImages().isEmpty()
                ? product.getImages().get(0) : null)
            .unitPrice(unitPrice)
            .quantity(request.getQuantity())
            .lineTotal(unitPrice.multiply(BigDecimal.valueOf(request.getQuantity())))
            .build();
    }

    private void recalculateOrderTotals(Order order) {
        BigDecimal subtotal = order.getOrderItems().stream()
            .map(OrderItem::getLineTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal shippingFee = calculateShippingFeeForAdmin(subtotal, order.getShippingMethod());

        order.setSubtotal(subtotal);
        order.setShippingFee(shippingFee);
        order.setTotalAmount(subtotal.add(shippingFee));
    }

    // Inner class cho calculation
    @Data
    @Builder
    private static class OrderCalculation {
        private BigDecimal subtotal;
        private BigDecimal shippingFee;
        private BigDecimal discountAmount;
        private BigDecimal totalAmount;
    }
}
