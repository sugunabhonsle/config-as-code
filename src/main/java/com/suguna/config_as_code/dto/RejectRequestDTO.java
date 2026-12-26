package com.suguna.config_as_code.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RejectRequestDTO {
    @NotBlank(message = "ApprovedBy is required")
    private String approvedBy;
    @NotBlank(message = "Rejection Reason is required")
    private String rejectionReason;


}
