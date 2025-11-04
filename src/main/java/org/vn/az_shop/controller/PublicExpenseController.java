package org.vn.az_shop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.dto.response.ExpenseResponse;
import org.vn.az_shop.service.IExpenseService;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/public/expenses")
@Tag(name = "Public Expense API", description = "API công khai cho chi phí")
@Slf4j
public class PublicExpenseController {

    @Autowired
    private IExpenseService expenseService;

    @GetMapping
    @Operation(summary = "Danh sách chi phí công khai", description = "Lấy danh sách chi phí với phân trang (dành cho khách hàng)")
    public ResponseEntity<ApiResponse<Page<ExpenseResponse>>> getPublicExpenses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String expenseType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            Sort sort = Sort.by(sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            
            // Chỉ cho phép tìm kiếm theo loại và thời gian, không cho phép tìm theo tên cụ thể
            Page<ExpenseResponse> response = expenseService.getExpensesWithFilters(
                    null, expenseType, startDate, endDate, pageable);
            
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách chi phí thành công"));
        } catch (Exception e) {
            log.error("Error getting public expenses", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/types")
    @Operation(summary = "Danh sách loại chi phí", description = "Lấy danh sách các loại chi phí đã sử dụng")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getExpenseTypes() {
        try {
            // Lấy tất cả chi phí và group theo type
            Page<ExpenseResponse> allExpenses = expenseService.getAllExpenses(PageRequest.of(0, 1000));
            
            Map<String, Long> typeCount = new HashMap<>();
            allExpenses.getContent().forEach(expense -> {
                String type = expense.getExpenseType();
                typeCount.put(type, typeCount.getOrDefault(type, 0L) + 1);
            });
            
            Map<String, Object> result = new HashMap<>();
            result.put("types", typeCount.keySet());
            result.put("typeCount", typeCount);
            
            return ResponseEntity.ok(ApiResponse.success(result, "Lấy danh sách loại chi phí thành công"));
        } catch (Exception e) {
            log.error("Error getting expense types", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/summary")
    @Operation(summary = "Tóm tắt chi phí", description = "Lấy thống kê tổng quan chi phí")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getExpenseSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            Page<ExpenseResponse> expenses;
            
            if (startDate != null && endDate != null) {
                expenses = expenseService.getExpensesWithFilters(null, null, startDate, endDate, 
                        PageRequest.of(0, 1000));
            } else {
                expenses = expenseService.getAllExpenses(PageRequest.of(0, 1000));
            }
            
            Map<String, Object> summary = new HashMap<>();
            summary.put("totalExpenses", expenses.getTotalElements());
            summary.put("totalAmount", expenses.getContent().stream()
                    .mapToDouble(e -> e.getAmount().doubleValue())
                    .sum());
            
            // Group by type
            Map<String, Double> amountByType = new HashMap<>();
            expenses.getContent().forEach(expense -> {
                String type = expense.getExpenseType();
                amountByType.put(type, amountByType.getOrDefault(type, 0.0) + expense.getAmount().doubleValue());
            });
            summary.put("amountByType", amountByType);
            
            return ResponseEntity.ok(ApiResponse.success(summary, "Lấy tóm tắt chi phí thành công"));
        } catch (Exception e) {
            log.error("Error getting expense summary", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Chi tiết chi phí", description = "Lấy thông tin chi tiết một chi phí")
    public ResponseEntity<ApiResponse<ExpenseResponse>> getExpenseById(@PathVariable Long id) {
        try {
            ExpenseResponse response = expenseService.getExpenseById(id);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thông tin chi phí thành công"));
        } catch (Exception e) {
            log.error("Error getting expense by id", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
