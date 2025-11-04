package org.vn.az_shop.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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
import org.vn.az_shop.dto.request.CreateExpenseRequest;
import org.vn.az_shop.dto.request.UpdateExpenseRequest;
import org.vn.az_shop.dto.response.ApiResponse;
import org.vn.az_shop.dto.response.ExpenseResponse;
import org.vn.az_shop.model.Expense;
import org.vn.az_shop.service.IExpenseService;
import org.vn.az_shop.utils.SecurityUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/expenses")
@Tag(name = "Expense Management", description = "API quản lý chi phí - Chỉ dành cho ADMIN")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('ADMIN')")
@CrossOrigin(origins = {"http://localhost:5173",  "http://admin.azshop168.vn/",
        "http://azshop168.vn/", "http://46.250.228.124"}, allowCredentials = "true")
@Slf4j
public class ExpenseController {

    @Autowired
    private IExpenseService expenseService;

    @PostMapping
    @Operation(summary = "Tạo chi phí mới", description = "Tạo chi phí mới trong hệ thống")
    public ResponseEntity<ApiResponse<ExpenseResponse>> createExpense(@Valid @RequestBody CreateExpenseRequest request) {
        try {
            Long userId = SecurityUtil.getCurrentUserId();
            ExpenseResponse response = expenseService.createExpense(request, userId);
            return ResponseEntity.ok(ApiResponse.success(response, "Tạo chi phí thành công"));
        } catch (Exception e) {
            log.error("Error creating expense", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật chi phí", description = "Cập nhật thông tin chi phí")
    public ResponseEntity<ApiResponse<ExpenseResponse>> updateExpense(
            @PathVariable Long id,
            @Valid @RequestBody UpdateExpenseRequest request) {
        try {
            Long userId = SecurityUtil.getCurrentUserId();
            ExpenseResponse response = expenseService.updateExpense(id, request, userId);
            return ResponseEntity.ok(ApiResponse.success(response, "Cập nhật chi phí thành công"));
        } catch (Exception e) {
            log.error("Error updating expense", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lấy chi phí theo ID", description = "Lấy thông tin chi tiết chi phí")
    public ResponseEntity<ApiResponse<ExpenseResponse>> getExpenseById(@PathVariable Long id) {
        try {
            ExpenseResponse response = expenseService.getExpenseById(id);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thông tin chi phí thành công"));
        } catch (Exception e) {
            log.error("Error getting expense", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa chi phí", description = "Xóa chi phí khỏi hệ thống")
    public ResponseEntity<ApiResponse<Void>> deleteExpense(@PathVariable Long id) {
        try {
            expenseService.deleteExpense(id);
            return ResponseEntity.ok(ApiResponse.success(null, "Xóa chi phí thành công"));
        } catch (Exception e) {
            log.error("Error deleting expense", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    @Operation(summary = "Danh sách chi phí", description = "Lấy danh sách chi phí với phân trang và tìm kiếm")
    public ResponseEntity<ApiResponse<Page<ExpenseResponse>>> getExpenses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String expenseName,
            @RequestParam(required = false) String expenseType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            Sort sort = Sort.by(sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<ExpenseResponse> response = expenseService.getExpensesWithFilters(
                    expenseName, expenseType, startDate, endDate, pageable);

            return ResponseEntity.ok(ApiResponse.success(response, "Lấy danh sách chi phí thành công"));
        } catch (Exception e) {
            log.error("Error getting expenses", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }



   /* @GetMapping("/stats/monthly")
    @Operation(summary = "Thống kê chi phí theo tháng", description = "Thống kê chi phí theo từng tháng")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMonthlyExpenseStats() {
        try {
            List<Map<String, Object>> response = expenseService.getMonthlyExpenseStats();
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thống kê chi phí theo tháng thành công"));
        } catch (Exception e) {
            log.error("Error getting monthly expense stats", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/stats/yearly")
    @Operation(summary = "Thống kê chi phí theo năm", description = "Thống kê chi phí theo từng năm")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getYearlyExpenseStats() {
        try {
            List<Map<String, Object>> response = expenseService.getYearlyExpenseStats();
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy thống kê chi phí theo năm thành công"));
        } catch (Exception e) {
            log.error("Error getting yearly expense stats", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }*/


   /* @GetMapping("/by-creator/{createdById}")
    @Operation(summary = "Chi phí theo người tạo", description = "Lấy danh sách chi phí theo người tạo")
    public ResponseEntity<ApiResponse<Page<ExpenseResponse>>> getExpensesByCreator(
            @PathVariable Long createdById,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<ExpenseResponse> response = expenseService.getExpensesByCreator(createdById, pageable);
            return ResponseEntity.ok(ApiResponse.success(response, "Lấy chi phí theo người tạo thành công"));
        } catch (Exception e) {
            log.error("Error getting expenses by creator", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }*/

    /*@GetMapping("/reference/{referenceNumber}")
    @Operation(summary = "Tìm chi phí theo số tham chiếu", description = "Tìm chi phí theo số tham chiếu")
    public ResponseEntity<ApiResponse<ExpenseResponse>> getExpenseByReferenceNumber(@PathVariable String referenceNumber) {
        try {
            ExpenseResponse response = expenseService.getExpenseByReferenceNumber(referenceNumber);
            return ResponseEntity.ok(ApiResponse.success(response, "Tìm chi phí thành công"));
        } catch (Exception e) {
            log.error("Error getting expense by reference number", e);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }*/
}
