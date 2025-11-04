package org.vn.az_shop.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.vn.az_shop.model.Policy;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePolicyRequest {
    
    @NotBlank(message = "Loại chính sách không được để trống")
    @Size(max = 255, message = "Loại chính sách không được vượt quá 255 ký tự")
    private String policyType;

    @NotBlank(message = "Tiêu đề không được để trống")
    @Size(max = 500, message = "Tiêu đề không được vượt quá 500 ký tự")
    private String title;

    @NotBlank(message = "Nội dung không được để trống")
    @Size(max = 50000, message = "Nội dung không được vượt quá 50000 ký tự")
    private String content;
}
