package com.travy.SpringRestAPI.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.travy.SpringRestAPI.Model.Loan;
import com.travy.SpringRestAPI.Model.User;
import com.travy.SpringRestAPI.Model.Wallet;
import com.travy.SpringRestAPI.Model.Transaction;
import com.travy.SpringRestAPI.Payload.Loan.LoanApplicationRequest;
import com.travy.SpringRestAPI.Payload.Loan.LoanResponse;
import com.travy.SpringRestAPI.Repository.LoanRepository;
import com.travy.SpringRestAPI.Repository.UserRepository;
import com.travy.SpringRestAPI.Repository.WalletRepository;
import com.travy.SpringRestAPI.Repository.TransactionRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class LoanService {

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private LoanNotificationProducer notificationProducer;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public LoanResponse applyForLoan(String email, LoanApplicationRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User profile context not found"));

        Wallet wallet = walletRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No wallet found. A funded wallet is required."));

        if (wallet.getWalletBalance().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wallet must be funded to apply for a loan.");
        }

        BigDecimal maxLoanLimit = wallet.getWalletBalance().multiply(new BigDecimal("3"));
        if (request.getLoanAmount().compareTo(maxLoanLimit) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Requested amount exceeds the 3x leverage limit. Maximum allowed: " + maxLoanLimit);
        }

        if (request.getLoanAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Loan requested amount must be greater than zero");
        }

        List<Loan> activeLoans = loanRepository.findByUserIdAndLoanStatus(user.getId(), 0);
        List<Loan> disbursedLoans = loanRepository.findByUserIdAndLoanStatus(user.getId(), 2);
        if (!activeLoans.isEmpty() || !disbursedLoans.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot process application; an outstanding loan obligation exists.");
        }

        BigDecimal interestRate = new BigDecimal("5.00");
        BigDecimal interestAmount = request.getLoanAmount().multiply(interestRate.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
        BigDecimal totalRepayment = request.getLoanAmount().add(interestAmount);

        String scheduleJson;
        try {
            ArrayNode scheduleArray = objectMapper.createArrayNode();
            ObjectNode installment = objectMapper.createObjectNode();
            installment.put("installmentNumber", 1);
            installment.put("dueDate", LocalDate.now().plusDays(request.getDurationInDays()).toString());
            installment.put("amountDue", totalRepayment.setScale(2, RoundingMode.HALF_UP).toString());
            scheduleArray.add(installment);
            scheduleJson = objectMapper.writeValueAsString(scheduleArray);
        } catch (Exception e) {
            scheduleJson = "[]";
        }

        Loan loan = new Loan();
        loan.setUserId(user.getId());
        loan.setLoanAmount(request.getLoanAmount());
        loan.setInterestRate(interestRate);
        loan.setLoanDuration(request.getDurationInDays());
        loan.setLoanStatus(0);
        loan.setRepaymentSchedule(scheduleJson);

        Loan savedLoan = loanRepository.save(loan);
        return mapToResponse(savedLoan);
    }

    @Transactional
    public LoanResponse approveLoan(UUID loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan application record not found"));

        if (loan.getLoanStatus() != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Loan state is no longer open for approval modifications");
        }

        loan.setLoanStatus(1);
        Loan approvedLoan = loanRepository.save(loan);
        
        notificationProducer.sendLoanApprovalNotification(loan.getUserId().toString(), loan.getLoanId().toString());
        
        return mapToResponse(approvedLoan);
    }

    @Transactional
    public LoanResponse disburseLoan(UUID loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan target not found"));

        if (loan.getLoanStatus() != 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Loan must be explicitly approved before disbursement execution");
        }

        Wallet wallet = walletRepository.findByUserId(loan.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Target recipient wallet details missing"));

        wallet.setWalletBalance(wallet.getWalletBalance().add(loan.getLoanAmount()));
        walletRepository.save(wallet);

        loan.setLoanStatus(2);
        Loan updatedLoan = loanRepository.save(loan);

        String reference = "LND-" + UUID.randomUUID().toString().replaceAll("-", "").toUpperCase().substring(0, 12);
        Transaction transaction = new Transaction();
        transaction.setUserId(loan.getUserId());
        transaction.setWalletId(wallet.getWalletId());
        transaction.setTransactionType("LOAN_DISBURSEMENT");
        transaction.setAmount(loan.getLoanAmount());
        transaction.setTransactionStatus(1);
        transaction.setReferenceNumber(reference);
        transactionRepository.save(transaction);

        return mapToResponse(updatedLoan);
    }

    @Transactional
    public LoanResponse repayLoan(UUID loanId, BigDecimal repaymentAmount) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Target active loan not found"));

        if (loan.getLoanStatus() != 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected loan metadata is not in an active disbursed state");
        }

        Wallet wallet = walletRepository.findByUserId(loan.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User wallet records missing"));

        BigDecimal interestAmount = loan.getLoanAmount().multiply(loan.getInterestRate().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
        BigDecimal totalObligation = loan.getLoanAmount().add(interestAmount);

        if (repaymentAmount.compareTo(totalObligation) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Partial payments not supported; full repayment balance required: " + totalObligation);
        }

        if (wallet.getWalletBalance().compareTo(totalObligation) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient wallet balance to cover the total loan payoff sum");
        }

        wallet.setWalletBalance(wallet.getWalletBalance().subtract(totalObligation));
        walletRepository.save(wallet);

        loan.setLoanStatus(3);
        Loan repaidLoan = loanRepository.save(loan);

        String reference = "LRP-" + UUID.randomUUID().toString().replaceAll("-", "").toUpperCase().substring(0, 12);
        Transaction transaction = new Transaction();
        transaction.setUserId(loan.getUserId());
        transaction.setWalletId(wallet.getWalletId());
        transaction.setTransactionType("REPAYMENT");
        transaction.setAmount(totalObligation);
        transaction.setTransactionStatus(1);
        transaction.setReferenceNumber(reference);
        transactionRepository.save(transaction);

        notificationProducer.sendRepaymentNotification(loan.getUserId().toString(), loan.getLoanId().toString());

        return mapToResponse(repaidLoan);
    }

    // Processing hooks invoked directly by background cron scheduler managers
    @Transactional
    public void processAutomatedSystemChecks() {
        List<Loan> activeDisbursedLoans = loanRepository.findByLoanStatus(2); // 2 = Disbursed
        LocalDate today = LocalDate.now();

        for (Loan loan : activeDisbursedLoans) {
            try {
                JsonNode rootNode = objectMapper.readTree(loan.getRepaymentSchedule());
                if (rootNode.isArray() && rootNode.size() > 0) {
                    JsonNode detailsNode = rootNode.get(0);
                    LocalDate dueDate = LocalDate.parse(detailsNode.get("dueDate").asText());

                    // Check Condition 1: Loan is overdue -> Mark as Defaulted
                    if (today.isAfter(dueDate)) {
                        loan.setLoanStatus(4); // 4 = Defaulted
                        loanRepository.save(loan);
                        log.info("CRON_SCHEDULER: Marked Loan ID " + loan.getLoanId() + " as DEFAULTED due to missed timeline.");
                    }
                    // Check Condition 2: Due Date is tomorrow -> Dispatch Reminder Notification
                    else if (today.plusDays(1).equals(dueDate)) {
                        log.info("CRON_SCHEDULER: Dispatching urgent reminder notice for upcoming Loan payoff limit: " + loan.getLoanId());
                    }
                }
            } catch (Exception e) {
                log.error("CRON_ERROR: Failed parsing repayment metadata sequence configuration parameters for loan object index " + loan.getLoanId(), e);
            }
        }
    }

    @Transactional(readOnly = true)
    public LoanResponse getLoanDetails(UUID loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan record not found"));
        return mapToResponse(loan);
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> getLoansHistory(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User profile context not found"));
        return loanRepository.findByUserId(user.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> getAllSystemLoans() {
        return loanRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private LoanResponse mapToResponse(Loan loan) {
        return new LoanResponse(
                loan.getLoanId(),
                loan.getUserId(),
                loan.getLoanAmount(),
                loan.getInterestRate(),
                loan.getLoanDuration(),
                loan.getLoanStatus(),
                loan.getRepaymentSchedule(),
                loan.getCreatedDate()
        );
    }
}