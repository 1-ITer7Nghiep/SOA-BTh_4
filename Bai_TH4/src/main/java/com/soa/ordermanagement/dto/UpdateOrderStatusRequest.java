package com.soa.ordermanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateOrderStatusRequest {
    
    @NotBlank(message = "Trạng thái không được để trống")
    @Pattern(regexp = "pending|completed|cancelled", 
             message = "Trạng thái phải là: pending, completed, hoặc cancelled")
    private String status;
}
