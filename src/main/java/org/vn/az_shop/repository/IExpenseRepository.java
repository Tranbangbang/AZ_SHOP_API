package org.vn.az_shop.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.vn.az_shop.model.Expense;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IExpenseRepository extends JpaRepository<Expense, Long> {

    // Tìm kiếm theo tên chi phí
    Page<Expense> findByExpenseNameContainingIgnoreCase(String expenseName, Pageable pageable);

    // Tìm kiếm theo loại chi phí
    Page<Expense> findByExpenseTypeContainingIgnoreCase(String expenseType, Pageable pageable);

    // Tìm kiếm theo khoảng thời gian (dựa trên created_at)
    Page<Expense> findByCreatedAtBetween(LocalDateTime startDateTime, LocalDateTime endDateTime, Pageable pageable);

    // Tìm kiếm kết hợp tên và loại
    Page<Expense> findByExpenseNameContainingIgnoreCaseAndExpenseTypeContainingIgnoreCase(
            String expenseName, String expenseType, Pageable pageable);

    // Tìm kiếm kết hợp tên và thời gian
    Page<Expense> findByExpenseNameContainingIgnoreCaseAndCreatedAtBetween(
            String expenseName, LocalDateTime startDateTime, LocalDateTime endDateTime, Pageable pageable);

    // Tìm kiếm kết hợp loại và thời gian
    Page<Expense> findByExpenseTypeContainingIgnoreCaseAndCreatedAtBetween(
            String expenseType, LocalDateTime startDateTime, LocalDateTime endDateTime, Pageable pageable);

    // Tìm kiếm kết hợp tất cả
    Page<Expense> findByExpenseNameContainingIgnoreCaseAndExpenseTypeContainingIgnoreCaseAndCreatedAtBetween(
            String expenseName, String expenseType, LocalDateTime startDateTime, LocalDateTime endDateTime, Pageable pageable);

    // Thống kê chi phí theo khoảng thời gian
    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e " +
           "WHERE e.createdAt BETWEEN :startDate AND :endDate")
    BigDecimal getTotalExpensesByDateRange(@Param("startDate") LocalDateTime startDate,
                                          @Param("endDate") LocalDateTime endDate);

    // Thống kê chi phí theo loại và khoảng thời gian
    @Query("SELECT e.expenseType, COALESCE(SUM(e.amount), 0), COUNT(e), COALESCE(AVG(e.amount), 0) FROM Expense e " +
           "WHERE e.createdAt BETWEEN :startDate AND :endDate " +
           "GROUP BY e.expenseType " +
           "ORDER BY SUM(e.amount) DESC")
    List<Object[]> getExpenseStatsByTypeAndDateRange(@Param("startDate") LocalDateTime startDate,
                                                    @Param("endDate") LocalDateTime endDate);

    // Thống kê chi phí theo ngày cho biểu đồ
    @Query("SELECT DATE(e.createdAt), SUM(e.amount), COUNT(e) FROM Expense e " +
           "WHERE e.createdAt BETWEEN :startDate AND :endDate " +
           "GROUP BY DATE(e.createdAt) " +
           "ORDER BY DATE(e.createdAt)")
    List<Object[]> getDailyExpenseStats(@Param("startDate") LocalDateTime startDate,
                                       @Param("endDate") LocalDateTime endDate);

    // Thống kê chi phí theo ngày và loại
    @Query("SELECT DATE(e.createdAt), e.expenseType, SUM(e.amount) FROM Expense e " +
           "WHERE e.createdAt BETWEEN :startDate AND :endDate " +
           "GROUP BY DATE(e.createdAt), e.expenseType " +
           "ORDER BY DATE(e.createdAt), e.expenseType")
    List<Object[]> getDailyExpenseStatsByType(@Param("startDate") LocalDateTime startDate,
                                             @Param("endDate") LocalDateTime endDate);

    // Global search cho expenses
    @Query("SELECT e FROM Expense e WHERE " +
           "LOWER(e.expenseName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(e.expenseType) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(e.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Expense> globalSearchExpenses(@Param("query") String query, Pageable pageable);

}
