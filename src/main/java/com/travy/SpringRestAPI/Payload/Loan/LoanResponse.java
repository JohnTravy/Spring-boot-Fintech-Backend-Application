package com.travy.SpringRestAPI.Payload.Loan;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class LoanResponse {
    private UUID loanId;
    private UUID userId;
    private BigDecimal loanAmount;
    private BigDecimal interestRate;
    private Integer loanDuration;
    private Integer loanStatus;
    private String repaymentSchedule;
    private LocalDateTime createdDate;
}