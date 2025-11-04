package org.vn.az_shop.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.vn.az_shop.dto.request.CreateExpenseRequest;
import org.vn.az_shop.dto.request.UpdateExpenseRequest;
import org.vn.az_shop.dto.response.ExpenseResponse;
import org.vn.az_shop.exception.ResourceNotFoundException;
import org.vn.az_shop.model.Account;
import org.vn.az_shop.model.Expense;
import org.vn.az_shop.repository.IAccountRepository;
import org.vn.az_shop.repository.IExpenseRepository;
import org.vn.az_shop.service.IExpenseService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class ExpenseServiceImpl implements IExpenseService {

    @Autowired
    private IExpenseRepository expenseRepository;

    @Autowired
    private IAccountRepository accountRepository;

    @Override
    public ExpenseResponse createExpense(CreateExpenseRequest request, Long userId) {
        try {
            log.info("Creating expense: {}", request.getExpenseName());

            // Create expense
            Expense expense = Expense.builder()
                    .expenseName(request.getExpenseName())
                    .amount(request.getAmount())
                    .expenseType(request.getExpenseType())
                    .description(request.getDescription())
                    .build();

            Expense savedExpense = expenseRepository.save(expense);
            log.info("Expense created successfully with ID: {}", savedExpense.getId());

            return convertToExpenseResponse(savedExpense);

        } catch (Exception e) {
            log.error("Error creating expense", e);
            throw new RuntimeException("Đã xảy ra lỗi khi tạo chi phí: " + e.getMessage());
        }
    }

    @Override
    public ExpenseResponse updateExpense(Long expenseId, UpdateExpenseRequest request, Long userId) {
        try {
            log.info("Updating expense with ID: {}", expenseId);

            // Validate expense exists
            Expense expense = expenseRepository.findById(expenseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chi phí"));

            // Update expense fields
            expense.setExpenseName(request.getExpenseName());
            expense.setAmount(request.getAmount());
            expense.setExpenseType(request.getExpenseType());
            expense.setDescription(request.getDescription());

            Expense updatedExpense = expenseRepository.save(expense);
            log.info("Expense updated successfully with ID: {}", updatedExpense.getId());

            return convertToExpenseResponse(updatedExpense);

        } catch (Exception e) {
            log.error("Error updating expense", e);
            throw new RuntimeException("Đã xảy ra lỗi khi cập nhật chi phí: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseById(Long expenseId) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chi phí"));
        return convertToExpenseResponse(expense);
    }

    @Override
    public void deleteExpense(Long expenseId) {
        try {
            log.info("Deleting expense with ID: {}", expenseId);

            // Validate expense exists
            if (!expenseRepository.existsById(expenseId)) {
                throw new ResourceNotFoundException("Không tìm thấy chi phí");
            }

            expenseRepository.deleteById(expenseId);
            log.info("Expense deleted successfully with ID: {}", expenseId);

        } catch (Exception e) {
            log.error("Error deleting expense", e);
            throw new RuntimeException("Đã xảy ra lỗi khi xóa chi phí: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseResponse> getAllExpenses(Pageable pageable) {
        Page<Expense> expenses = expenseRepository.findAll(pageable);
        return expenses.map(this::convertToExpenseResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseResponse> getExpensesWithFilters(
            String expenseName,
            String expenseType,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable) {
        try {
            log.info("Getting expenses with filters - name: {}, type: {}, startDate: {}, endDate: {}",
                    expenseName, expenseType, startDate, endDate);

            Page<Expense> expenses;

            // Convert LocalDate to LocalDateTime for database query
            LocalDateTime startDateTime = startDate != null ? startDate.atStartOfDay() : null;
            LocalDateTime endDateTime = endDate != null ? endDate.atTime(23, 59, 59) : null;

            // Determine which query method to use based on provided filters
            boolean hasName = expenseName != null && !expenseName.trim().isEmpty();
            boolean hasType = expenseType != null && !expenseType.trim().isEmpty();
            boolean hasDateRange = startDateTime != null && endDateTime != null;

            if (hasName && hasType && hasDateRange) {
                // All filters
                expenses = expenseRepository.findByExpenseNameContainingIgnoreCaseAndExpenseTypeContainingIgnoreCaseAndCreatedAtBetween(
                        expenseName.trim(), expenseType.trim(), startDateTime, endDateTime, pageable);
            } else if (hasName && hasType) {
                // Name and type
                expenses = expenseRepository.findByExpenseNameContainingIgnoreCaseAndExpenseTypeContainingIgnoreCase(
                        expenseName.trim(), expenseType.trim(), pageable);
            } else if (hasName && hasDateRange) {
                // Name and date range
                expenses = expenseRepository.findByExpenseNameContainingIgnoreCaseAndCreatedAtBetween(
                        expenseName.trim(), startDateTime, endDateTime, pageable);
            } else if (hasType && hasDateRange) {
                // Type and date range
                expenses = expenseRepository.findByExpenseTypeContainingIgnoreCaseAndCreatedAtBetween(
                        expenseType.trim(), startDateTime, endDateTime, pageable);
            } else if (hasName) {
                // Name only
                expenses = expenseRepository.findByExpenseNameContainingIgnoreCase(expenseName.trim(), pageable);
            } else if (hasType) {
                // Type only
                expenses = expenseRepository.findByExpenseTypeContainingIgnoreCase(expenseType.trim(), pageable);
            } else if (hasDateRange) {
                // Date range only
                expenses = expenseRepository.findByCreatedAtBetween(startDateTime, endDateTime, pageable);
            } else {
                // No filters - get all
                expenses = expenseRepository.findAll(pageable);
            }

            return expenses.map(this::convertToExpenseResponse);

        } catch (Exception e) {
            log.error("Error getting expenses with filters", e);
            throw new RuntimeException("Đã xảy ra lỗi khi tìm kiếm chi phí: " + e.getMessage());
        }
    }

    @Override
    public Page<ExpenseResponse> getExpensesByCreator(Long createdById, Pageable pageable) {
        return null;
    }

    @Override
    public ExpenseResponse getExpenseByReferenceNumber(String referenceNumber) {
        return null;
    }


    // Helper method
    private ExpenseResponse convertToExpenseResponse(Expense expense) {
        return ExpenseResponse.builder()
                .id(expense.getId())
                .expenseName(expense.getExpenseName())
                .amount(expense.getAmount())
                .expenseType(expense.getExpenseType())
                .description(expense.getDescription())
                .createdAt(expense.getCreatedAt())
                .updatedAt(expense.getUpdatedAt())
                .build();
    }
}
