package com.travy.SpringRestAPI.Model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@ToString
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "loan_id", columnDefinition = "BINARY(16)", updatable = false, nullable = false)
    private UUID loanId;

    @Column(name = "user_id", columnDefinition = "BINARY(16)", nullable = false)
    private UUID userId;

    @Column(name = "loan_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal loanAmount;

    @Column(name = "interest_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal interestRate;

    @Column(name = "loan_duration", nullable = false)
    private Integer loanDuration;

    @Column(name = "loan_status", nullable = false)
    private Integer loanStatus;

    @Column(name = "repayment_schedule", columnDefinition = "JSON")
    private String repaymentSchedule;

    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate;

    @PrePersist
    public void prePersist() {
        this.createdDate = LocalDateTime.now();
        if (this.loanStatus == null) this.loanStatus = 0;
    }
}
