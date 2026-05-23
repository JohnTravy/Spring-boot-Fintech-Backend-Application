package com.travy.SpringRestAPI.Payload.Loan;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoanApplicationRequest {
    
    @NotNull(message = "Loan amount is required")
    @DecimalMin(value = "1.00", message = "Loan amount must be at least 1.00")
    private BigDecimal loanAmount;
    
    @NotNull(message = "Loan duration is required")
    @Min(value = 1, message = "Duration must be at least 1 day")
    private Integer durationInDays;
}