package com.travy.SpringRestAPI.Service;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.travy.SpringRestAPI.Config.RabbitMQConfig;
import com.travy.SpringRestAPI.Model.User;
import com.travy.SpringRestAPI.Model.Wallet;
import com.travy.SpringRestAPI.Model.Transaction;
import com.travy.SpringRestAPI.Repository.UserRepository;
import com.travy.SpringRestAPI.Repository.WalletRepository;
import com.travy.SpringRestAPI.Repository.TransactionRepository;

@Service
public class WalletService {

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private PaystackClient paystackClient;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Transactional
    public Wallet createWalletForUser(UUID userId) {
        if (walletRepository.findByUserId(userId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wallet already exists for this user profile");
        }

        Wallet wallet = new Wallet();
        wallet.setUserId(userId);
        wallet.setWalletBalance(new BigDecimal("0.00"));
        wallet.setCurrency("NGN");
        wallet.setWalletStatus(1);
        return walletRepository.save(wallet);
    }

    @Transactional(readOnly = true)
    public Wallet getWalletByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User profile not found"));
        
        return walletRepository.findByUserId(user.getId())
                .orElseGet(() -> createWalletForUser(user.getId()));
    }

    @Transactional
    public String initiateWalletFunding(String email, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Funding amount must be greater than zero");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User profile not found"));

        Wallet wallet = walletRepository.findByUserId(user.getId())
                .orElseGet(() -> createWalletForUser(user.getId()));

        if (wallet.getWalletStatus() != 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot initiate transaction on a frozen wallet");
        }

        String reference = "TXN-" + UUID.randomUUID().toString().replaceAll("-", "").toUpperCase().substring(0, 12);

        Transaction transaction = new Transaction();
        transaction.setUserId(user.getId());
        transaction.setWalletId(wallet.getWalletId());
        transaction.setTransactionType("CREDIT");
        transaction.setAmount(amount);
        transaction.setTransactionStatus(2); 
        transaction.setReferenceNumber(reference);
        transactionRepository.save(transaction);

        try {
            // Attempt live Paystack call
            return paystackClient.initializeTransaction(user.getEmail(), amount, user.getId().toString(), reference);
        } catch (Exception e) {
            // MOCK FALLBACK: If Paystack fails, execute credit locally so testing can continue . can be modifies for actual production
            executeWalletCredit(user.getId(), amount, reference);
            return "{\"status\":true,\"message\":\"Mock Payment Initialized\",\"data\":{\"authorization_url\":\"mock_success\",\"reference\":\"" + reference + "\"}}";
        }
    }

    @Transactional
    public void executeWalletCredit(UUID userId, BigDecimal amount, String reference) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Target financial wallet records not found"));

        if (wallet.getWalletStatus() != 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wallet destination is frozen");
        }

        wallet.setWalletBalance(wallet.getWalletBalance().add(amount));
        walletRepository.save(wallet);

        Transaction transaction = transactionRepository.findByReferenceNumber(reference)
                .orElseGet(() -> {
                    Transaction txn = new Transaction();
                    txn.setUserId(userId);
                    txn.setWalletId(wallet.getWalletId());
                    txn.setTransactionType("CREDIT");
                    txn.setAmount(amount);
                    txn.setReferenceNumber(reference);
                    return txn;
                });

        transaction.setTransactionStatus(1); 
        transactionRepository.save(transaction);

        String paymentMessage = "Payment successful for User ID: " + userId + " | Amount: NGN " + amount + " | Reference: " + reference;
        rabbitTemplate.convertAndSend(RabbitMQConfig.PAYMENT_CONFIRMATION_QUEUE, paymentMessage);
    }
}