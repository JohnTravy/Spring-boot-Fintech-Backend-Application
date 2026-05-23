package com.travy.SpringRestAPI.Controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.travy.SpringRestAPI.Model.Wallet;
import com.travy.SpringRestAPI.Payload.Wallet.FundWalletRequest;
import com.travy.SpringRestAPI.Payload.Wallet.WalletBalanceResponse;
import com.travy.SpringRestAPI.Service.WalletService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/wallet")
public class WalletController {

    @Autowired
    private WalletService walletService;

    @GetMapping("/balance")
    @SecurityRequirement(name = "Koins-Fintech-API")
    public ResponseEntity<WalletBalanceResponse> getWalletBalance(Authentication authentication) {
        String email = authentication.getName();
        Wallet wallet = walletService.getWalletByEmail(email);
        
        WalletBalanceResponse response = new WalletBalanceResponse(
                wallet.getWalletBalance(),
                wallet.getCurrency(),
                wallet.getWalletStatus()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/fund")
    @SecurityRequirement(name = "Koins-Fintech-API")
    public ResponseEntity<Map<String, String>> fundWallet(@Valid @RequestBody FundWalletRequest fundRequest, 
                                                           Authentication authentication) {
        String email = authentication.getName();
        String authorizationUrl = walletService.initiateWalletFunding(email, fundRequest.getAmount());
        
        // Return authorization link to consumer to complete payment verification on Paystack checkout
        return ResponseEntity.ok(Map.of("authorization_url", authorizationUrl));
    }
}