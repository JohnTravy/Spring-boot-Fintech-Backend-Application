package com.travy.SpringRestAPI.Service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.travy.SpringRestAPI.Model.User;
import com.travy.SpringRestAPI.Model.Wallet;
import com.travy.SpringRestAPI.Payload.Loan.LoanApplicationRequest;
import com.travy.SpringRestAPI.Repository.*;

@ExtendWith(MockitoExtension.class)
public class LoanServiceTest {

    @Mock private LoanRepository loanRepository;
    @Mock private UserRepository userRepository;
    @Mock private WalletRepository walletRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private LoanNotificationProducer notificationProducer;

    @InjectMocks
    private LoanService loanService;

    @Test
    void applyForLoan_ShouldThrowException_WhenWalletNotFunded() {
        // Arrange
        String email = "test@example.com";
        User user = new User();
        user.setId(UUID.randomUUID());
        
        Wallet wallet = new Wallet();
        wallet.setWalletBalance(BigDecimal.ZERO); // Wallet empty

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(walletRepository.findByUserId(user.getId())).thenReturn(Optional.of(wallet));

        // Act & Assert
        assertThrows(ResponseStatusException.class, () -> {
            loanService.applyForLoan(email, new LoanApplicationRequest(new BigDecimal("1000"), 30));
        });
    }

    @Test
    void applyForLoan_ShouldThrowException_WhenAmountExceeds3xLimit() {
        // Arrange
        String email = "test@example.com";
        User user = new User();
        user.setId(UUID.randomUUID());
        
        Wallet wallet = new Wallet();
        wallet.setWalletBalance(new BigDecimal("100")); // Max loan 300

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(walletRepository.findByUserId(user.getId())).thenReturn(Optional.of(wallet));

        // Act & Assert
        assertThrows(ResponseStatusException.class, () -> {
            loanService.applyForLoan(email, new LoanApplicationRequest(new BigDecimal("500"), 30));
        });
    }

    @Test
    void approveLoan_ShouldUpdateStatus_AndTriggerNotification() {
        // Arrange
        UUID loanId = UUID.randomUUID();
        com.travy.SpringRestAPI.Model.Loan loan = new com.travy.SpringRestAPI.Model.Loan();
        loan.setLoanStatus(0); // Pending

        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        when(loanRepository.save(any())).thenReturn(loan);

        // Act
        loanService.approveLoan(loanId);

        // Assert
        assertEquals(1, loan.getLoanStatus());
        verify(notificationProducer, times(1)).sendLoanApprovalNotification(any(), any());
    }
}