package com.travy.SpringRestAPI.Controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.travy.SpringRestAPI.Model.Transaction;
import com.travy.SpringRestAPI.Model.User;
import com.travy.SpringRestAPI.Repository.TransactionRepository;
import com.travy.SpringRestAPI.Repository.UserRepository;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private UserRepository userRepository;

    // Endpoint 10: View transaction history specific to the authenticated user's wallet
    @GetMapping("/history")
    @SecurityRequirement(name = "Koins-Fintech-API")
    public ResponseEntity<List<Transaction>> getMyTransactionHistory(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User profile not found"));
        
        List<Transaction> transactions = transactionRepository.findByUserIdOrderByTimestampDesc(user.getId());
        return ResponseEntity.ok(transactions);
    }

    // Endpoint 17: List all transactions across the entire system
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Koins-Fintech-API")
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        return ResponseEntity.ok(transactionRepository.findAll());
    }

    // Endpoint 18: Fetch a specific transaction record by its UUID
    @GetMapping("/{transactionId}")
    @SecurityRequirement(name = "Koins-Fintech-API")
    public ResponseEntity<Transaction> getSingleTransaction(@PathVariable UUID transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction record not found"));
        
        return ResponseEntity.ok(transaction);
    }
}