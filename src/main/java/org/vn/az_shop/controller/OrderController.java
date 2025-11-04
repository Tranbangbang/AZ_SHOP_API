package org.vn.az_shop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.vn.az_shop.dto.request.AdminCreateOrderRequest;
import org.vn.az_shop.dto.request.CreateOrderRequest;
import org.vn.az_shop.dto.request.UpdateOrderRequest;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.dto.response.OrderResponse;
import org.vn.az_shop.model.Order;
import org.vn.az_shop.service.IOrderService;
import org.vn.az_shop.service.impl.OrderServiceImpl;
import org.vn.az_shop.utils.SecurityUtil;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api")
@Tag(name = "Order Management", description = "API quản lý đơn hàng")
@Slf4j
public class OrderController {

    @Autowired
    private IOrderService orderService;

    // ==================== PUBLIC APIs (Guest Users) ====================
    
    @PostMapping("/public/orders")
    @Operation(summary = "Tạo đơn hàng", description = "Tạo đơn hàng mới cho khách hàng (không cần đăng nhập)")
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        try {
            log.info("Creating order for customer: {}", request.getCustomerEmail());
            OrderResponse response = orderService.createOrder(request);
            return ResponseEntity.ok(ApiResponse.success(response, "Đặt hàng thành công"));
        } catch (Exception e) {
            log.error("Error creating order", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/public/orders/track")
    @Operation(summary = "Tra cứu đơn hàng", description = "Tra cứu đơn hàng bằng mã đơn hàng và email/số điện thoại")
    public ResponseEntity<ApiResponse<OrderResponse>> trackOrder(
            @RequestParam String orderNumber,
            @RequestParam String contact) {
        try {
            OrderResponse response = orderService.trackOrder(orderNumber, contact);
            return ResponseEntity.ok(ApiResponse.success(response, "Tra cứu đơn hàng thành công"));
        } catch (Exception e) {
            log.error("Error tracking order", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/public/orders/{orderNumber}/cancel")
    @Operation(summary = "Hủy đơn hàng", description = "Khách hàng tự hủy đơn hàng")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @PathVariable String orderNumber,
            @RequestParam String contact,
            @RequestParam(required = false) String reason) {
        try {
            String cancelReason = reason != null ? reason : "Khách hàng yêu cầu hủy";
            OrderResponse response = orderService.cancelOrder(orderNumber, contact, cancelReason);
            return ResponseEntity.ok(ApiResponse.success(response, "Hủy đơn hàng thành công"));
        } catch (Exception e) {
            log.error("Error cancelling order", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ==================== ADMIN APIs ====================
    
    @GetMapping("/admin/orders")
    @Operation(summary = "Danh sách đơn hàng", description = "Lấy danh sách đơn hàng với bộ lọc - Chỉ ADMIN")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status, // Đổi thành String để handle null
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            log.info("Getting orders with filters - page: {}, size: {}, keyword: {}, status: {}, fromDate: {}, toDate: {}, sortBy: {}, sortDir: {}",
                page, size, keyword, status, fromDate, toDate, sortBy, sortDir);

            // Validate sort field để tránh lỗi
            String validSortBy = validateSortField(sortBy);

            // Parse status string to enum (null if empty/invalid)
            Order.OrderStatus orderStatus = parseOrderStatus(status);
            log.info("Parsed status: {} -> {}", status, orderStatus);

            Sort sort = Sort.by(sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, validSortBy);
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<OrderResponse> response = orderService.getOrdersWithFilters(keyword, orderStatus, fromDate, toDate, pageable);
            log.info("Found {} orders", response.getTotalElements());
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách đơn hàng thành công"));
        } catch (Exception e) {
            log.error("Error getting orders with page={}, size={}, sortBy={}, sortDir={}, status={}",
                page, size, sortBy, sortDir, status, e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Lỗi phân trang: " + e.getMessage()));
        }
    }

    @GetMapping("/admin/orders/{orderId}")
    @Operation(summary = "Chi tiết đơn hàng", description = "Lấy chi tiết đơn hàng - Chỉ ADMIN")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long orderId) {
        try {
            OrderResponse response = orderService.getOrderById(orderId);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy chi tiết đơn hàng thành công"));
        } catch (Exception e) {
            log.error("Error getting order by ID", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/admin/orders/{orderId}/status")
    @Operation(summary = "Cập nhật trạng thái đơn hàng", description = "Admin cập nhật trạng thái đơn hàng (APPROVE/REJECT/COMPLETED)")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam String action, // "APPROVE" hoặc "REJECT"
            @RequestParam(required = false) String reason) {
        try {
            String adminUsername = SecurityUtil.getCurrentUser().getUsername();
            OrderResponse response;
            String message;

            switch (action.toUpperCase()) {
                case "APPROVE":
                    response = orderService.confirmOrder(orderId, adminUsername);
                    message = "Phê duyệt đơn hàng thành công";
                    break;
                case "COMPLETED":

                    response = orderService.completeOrder(orderId, adminUsername);
                    message = "Hoàn thành đơn hàng thành công";
                    break;
                case "REJECT":
                    String rejectReason = reason != null ? reason : "Đơn hàng không đáp ứng yêu cầu";
                    response = ((OrderServiceImpl) orderService).rejectOrder(orderId, adminUsername, rejectReason);
                    message = "Từ chối đơn hàng thành công";
                    break;

                default:
                    return ResponseEntity.badRequest().body(
                        ApiResponse.error("Action không hợp lệ. Chỉ chấp nhận: APPROVE, REJECT"));
            }

            return ResponseEntity.ok(ApiResponse.success(response, message));

        } catch (Exception e) {
            log.error("Error updating order status", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/admin/orders/pending")
    @Operation(summary = "Đơn hàng chờ xử lý", description = "Lấy danh sách đơn hàng chờ xử lý - Chỉ ADMIN")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getPendingOrders() {
        try {
            List<OrderResponse> response = orderService.getPendingOrders();
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy đơn hàng chờ xử lý thành công"));
        } catch (Exception e) {
            log.error("Error getting pending orders", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ==================== ADMIN ORDER MANAGEMENT ====================

    @PostMapping("/admin/orders")
    @Operation(summary = "Tạo đơn hàng", description = "Admin tạo đơn hàng cho khách hàng")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> createOrderByAdmin(
            @Valid @RequestBody AdminCreateOrderRequest request) {
        try {
            String adminUsername = SecurityUtil.getCurrentUser().getUsername();
            OrderResponse response = orderService.createOrderByAdmin(request, adminUsername);
            return ResponseEntity.ok(ApiResponse.success(response, "Tạo đơn hàng thành công"));
        } catch (Exception e) {
            log.error("Error creating order by admin", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }


    @PutMapping("/admin/orders/{orderId}")
    @Operation(summary = "Cập nhật đơn hàng", description = "Admin cập nhật thông tin đơn hàng")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderByAdmin(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderRequest request) {
        try {
            String adminUsername = SecurityUtil.getCurrentUser().getUsername();
            OrderResponse response = orderService.updateOrderByAdmin(orderId, request, adminUsername);
            return ResponseEntity.ok(ApiResponse.success(response, "Cập nhật đơn hàng thành công"));
        } catch (Exception e) {
            log.error("Error updating order by admin", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/admin/orders/{orderId}")
    @Operation(summary = "Xóa đơn hàng", description = "Admin xóa đơn hàng hoàn toàn")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteOrderByAdmin(
            @PathVariable Long orderId,
            @RequestParam(required = false) String reason) {
        try {
            String adminUsername = SecurityUtil.getCurrentUser().getUsername();
            String deleteReason = reason != null ? reason : "Xóa bởi admin";
            orderService.deleteOrderByAdmin(orderId, adminUsername, deleteReason);
            return ResponseEntity.ok(ApiResponse.success(null, "Xóa đơn hàng thành công"));
        } catch (Exception e) {
            log.error("Error deleting order by admin", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
/*
    @PutMapping("/admin/orders/{orderId}/process")
    @Operation(summary = "Xử lý đơn hàng", description = "Admin chuyển đơn hàng sang trạng thái PROCESSING")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> processOrder(@PathVariable Long orderId) {
        try {
            String adminUsername = SecurityUtil.getCurrentUser().getUsername();
            OrderResponse response = orderService.processOrder(orderId, adminUsername);
            return ResponseEntity.ok(ApiResponse.success(response, "Đơn hàng đang được xử lý"));
        } catch (Exception e) {
            log.error("Error processing order", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }*/

    /*@PutMapping("/admin/orders/{orderId}/ship")
    @Operation(summary = "Giao hàng", description = "Admin chuyển đơn hàng sang trạng thái SHIPPING")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> shipOrder(
            @PathVariable Long orderId,
            @RequestParam(required = false) String trackingNumber) {
        try {
            String adminUsername = SecurityUtil.getCurrentUser().getUsername();
            OrderResponse response = orderService.shipOrder(orderId, adminUsername, trackingNumber);
            return ResponseEntity.ok(ApiResponse.success(response, "Đơn hàng đang được giao"));
        } catch (Exception e) {
            log.error("Error shipping order", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }*/

    /*@PutMapping("/admin/orders/{orderId}/deliver")
    @Operation(summary = "Hoàn thành giao hàng", description = "Admin chuyển đơn hàng sang trạng thái DELIVERED")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> deliverOrder(@PathVariable Long orderId) {
        try {
            String adminUsername = SecurityUtil.getCurrentUser().getUsername();
            OrderResponse response = orderService.deliverOrder(orderId, adminUsername);
            return ResponseEntity.ok(ApiResponse.success(response, "Đơn hàng đã được giao thành công"));
        } catch (Exception e) {
            log.error("Error delivering order", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }*/

    @PutMapping("/admin/orders/{orderId}/cancel")
    @Operation(summary = "Hủy đơn hàng", description = "Admin hủy đơn hàng")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrderByAdmin(
            @PathVariable Long orderId,
            @RequestParam(required = false) String reason) {
        try {
            String adminUsername = SecurityUtil.getCurrentUser().getUsername();
            String cancelReason = reason != null ? reason : "Hủy bởi admin";
            OrderResponse response = orderService.cancelOrderByAdmin(orderId, adminUsername, cancelReason);
            return ResponseEntity.ok(ApiResponse.success(response, "Đơn hàng đã được hủy"));
        } catch (Exception e) {
            log.error("Error cancelling order by admin", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/admin/orders/stats")
    @Operation(summary = "Thống kê đơn hàng", description = "Thống kê tổng quan đơn hàng - Chỉ ADMIN")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<OrderStatsResponse>> getOrderStats() {
        try {
            OrderStatsResponse stats = OrderStatsResponse.builder()
                .todayOrderCount(orderService.getTodayOrderCount())
                .totalOrderCount(orderService.getTotalOrderCount())
                .pendingOrderCount((long) orderService.getPendingOrders().size())
                .build();

            return ResponseEntity.ok(ApiResponse.success(stats, "Lấy thống kê đơn hàng thành công"));
        } catch (Exception e) {
            log.error("Error getting order stats", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // Inner class cho stats response
    @lombok.Data
    @lombok.Builder
    private static class OrderStatsResponse {
        private Long todayOrderCount;
        private Long totalOrderCount;
        private Long pendingOrderCount;
    }

    // Helper method để validate sort field
    private String validateSortField(String sortBy) {
        // Danh sách các field hợp lệ để sort
        Set<String> validSortFields = Set.of(
            "id", "orderNumber", "customerName", "customerEmail",
            "orderStatus", "totalAmount", "createdAt", "updatedAt"
        );

        if (validSortFields.contains(sortBy)) {
            return sortBy;
        }

        // Default fallback
        return "createdAt";
    }

    // Helper method để parse order status
    private Order.OrderStatus parseOrderStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return null; // Null = hiển thị tất cả
        }

        try {
            return Order.OrderStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            log.warn("Invalid order status: {}, ignoring filter", status);
            return null; // Invalid status = hiển thị tất cả
        }
    }
}
