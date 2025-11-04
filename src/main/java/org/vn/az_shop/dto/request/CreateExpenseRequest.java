package org.vn.az_shop.dto.request;

import jakarta.validation.constraints.*;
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
public class CreateExpenseRequest {
    
    @NotBlank(message = "Tên chi phí không được để trống")
    @Size(max = 255, message = "Tên chi phí không được vượt quá 255 ký tự")
    private String expenseName;

    @NotNull(message = "Số tiền không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Số tiền phải lớn hơn 0")
    @Digits(integer = 13, fraction = 2, message = "Số tiền không hợp lệ")
    private BigDecimal amount;

    @NotBlank(message = "Loại chi phí không được để trống")
    @Size(max = 255, message = "Loại chi phí không được vượt quá 255 ký tự")
    private String expenseType;

    @Size(max = 5000, message = "Mô tả không được vượt quá 5000 ký tự")
    private String description;
    
    private String receiptUrl; // URL ảnh hóa đơn/chứng từ
    
    @Size(max = 100, message = "Số tham chiếu không được vượt quá 100 ký tự")
    private String referenceNumber;

    
    @Size(max = 5000, message = "Ghi chú không được vượt quá 5000 ký tự")
    private String notes;
}
