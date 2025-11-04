package org.vn.az_shop.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vn.az_shop.dto.request.CreateExpenseRequest;
import org.vn.az_shop.dto.request.UpdateExpenseRequest;
import org.vn.az_shop.dto.response.ExpenseResponse;
import org.vn.az_shop.model.Expense;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface IExpenseService {
    
    /**
     * Tạo chi phí mới
     */
    ExpenseResponse createExpense(CreateExpenseRequest request, Long userId);
    
    /**
     * Cập nhật chi phí
     */
    ExpenseResponse updateExpense(Long expenseId, UpdateExpenseRequest request, Long userId);
    
    /**
     * Lấy chi phí theo ID
     */
    ExpenseResponse getExpenseById(Long expenseId);
    
    /**
     * Xóa chi phí
     */
    void deleteExpense(Long expenseId);
    
    /**
     * Lấy tất cả chi phí với phân trang
     */
    Page<ExpenseResponse> getAllExpenses(Pageable pageable);

    /**
     * Lấy danh sách chi phí với tìm kiếm và lọc
     */
    Page<ExpenseResponse> getExpensesWithFilters(
            String expenseName,
            String expenseType,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable);
    
    /**
     * Lấy chi phí theo người tạo
     */
    Page<ExpenseResponse> getExpensesByCreator(Long createdById, Pageable pageable);
    
    /**
     * Tìm chi phí theo số tham chiếu
     */
    ExpenseResponse getExpenseByReferenceNumber(String referenceNumber);
}
