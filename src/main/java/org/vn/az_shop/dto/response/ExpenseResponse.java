package org.vn.az_shop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.vn.az_shop.model.Expense;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseResponse {
    
    private Long id;
    private String expenseName;
    private BigDecimal amount;
    private String expenseType;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
