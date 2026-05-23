package com.travy.SpringRestAPI.Controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.travy.SpringRestAPI.Payload.Loan.LoanApplicationRequest;
import com.travy.SpringRestAPI.Payload.Loan.LoanRepaymentRequest;
import com.travy.SpringRestAPI.Payload.Loan.LoanResponse;
import com.travy.SpringRestAPI.Service.LoanService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/loans")
public class LoanController {

    @Autowired
    private LoanService loanService;

    @PostMapping("/apply")
    @SecurityRequirement(name = "Koins-Fintech-API")
    public ResponseEntity<LoanResponse> applyForLoan(@Valid @RequestBody LoanApplicationRequest applicationRequest,
                                                     Authentication authentication) {
        String email = authentication.getName();
        LoanResponse response = loanService.applyForLoan(email, applicationRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    @SecurityRequirement(name = "Koins-Fintech-API")
    public ResponseEntity<List<LoanResponse>> getMyLoanHistory(Authentication authentication) {
        String email = authentication.getName();
        List<LoanResponse> history = loanService.getLoansHistory(email);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/{loanId}")
    @SecurityRequirement(name = "Koins-Fintech-API")
    public ResponseEntity<LoanResponse> getLoanDetails(@PathVariable UUID loanId) {
        LoanResponse response = loanService.getLoanDetails(loanId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/repay/{loanId}")
    @SecurityRequirement(name = "Koins-Fintech-API")
    public ResponseEntity<LoanResponse> clearLoanBalance(@Valid @PathVariable UUID loanId,
                                                         @RequestBody LoanRepaymentRequest repaymentRequest) {
        LoanResponse response = loanService.repayLoan(loanId, repaymentRequest.getAmount());
        return ResponseEntity.ok(response);
    }

    // --- Administrative Infrastructure Control Routes ---

    @PostMapping("/approve/{loanId}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Koins-Fintech-API")
    public ResponseEntity<LoanResponse> adminApproveLoan(@PathVariable UUID loanId) {
        LoanResponse response = loanService.approveLoan(loanId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/disburse/{loanId}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Koins-Fintech-API")
    public ResponseEntity<LoanResponse> adminDisburseLoan(@PathVariable UUID loanId) {
        LoanResponse response = loanService.disburseLoan(loanId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Koins-Fintech-API")
    public ResponseEntity<List<LoanResponse>> adminGetAllLoans() {
        List<LoanResponse> loans = loanService.getAllSystemLoans();
        return ResponseEntity.ok(loans);
    }
}