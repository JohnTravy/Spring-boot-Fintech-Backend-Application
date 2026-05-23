package com.travy.SpringRestAPI.Controller;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travy.SpringRestAPI.Model.Transaction;
import com.travy.SpringRestAPI.Repository.TransactionRepository;
import com.travy.SpringRestAPI.Service.WalletService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/webhook/paystack")
@Slf4j
public class PaystackWebhookController {

    @Value("${paystack.secret.key}")
    private String paystackSecretKey;

    @Autowired
    private WalletService walletService;

    @Autowired
    private TransactionRepository transactionRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping
    public ResponseEntity<String> handlePaystackWebhook(
            @RequestBody String payload,
            @RequestHeader(value = "x-paystack-signature", required = false) String signature) {

        try {
            // 1. Cryptographic Signature Validation
            if (signature == null || !verifySignature(payload, signature)) {
                log.warn("Invalid Paystack webhook signature detected. Potential spoofing attempt.");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid signature");
            }

            // 2. Parse Event Payload
            JsonNode root = objectMapper.readTree(payload);
            String event = root.path("event").asText();

            // 3. Process Only Successful Charges
            if ("charge.success".equals(event)) {
                JsonNode data = root.path("data");
                String reference = data.path("reference").asText();
                
                // Paystack returns amount in kobo, convert back to whole decimal
                BigDecimal amountInKobo = new BigDecimal(data.path("amount").asText());
                BigDecimal actualAmount = amountInKobo.divide(new BigDecimal("100"));
                
                String userIdStr = data.path("metadata").path("user_id").asText();
                UUID userId = UUID.fromString(userIdStr);

                // 4. Idempotency Check: Prevent duplicate funding if Paystack retries the hook
                Optional<Transaction> existingTxn = transactionRepository.findByReferenceNumber(reference);
                if (existingTxn.isPresent() && existingTxn.get().getTransactionStatus() == 1) {
                    log.info("Transaction reference {} already processed successfully. Ignoring duplicate webhook.", reference);
                    return ResponseEntity.ok("Already processed");
                }

                // 5. Execute Atomic Wallet Credit
                walletService.executeWalletCredit(userId, actualAmount, reference);
                log.info("Successfully funded wallet for user {} with amount {}", userId, actualAmount);
            }

            return ResponseEntity.ok("Webhook processed successfully");

        } catch (Exception e) {
            log.error("Failed to process Paystack webhook payload: " + e.getMessage(), e);
            // Returning 200 prevents Paystack from retrying unparseable logic errors infinitely
            return ResponseEntity.status(HttpStatus.OK).body("Webhook processing encountered an error but was caught safely");
        }
    }

    private boolean verifySignature(String payload, String signature) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            SecretKeySpec secretKeySpec = new SecretKeySpec(paystackSecretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString().equals(signature);
        } catch (Exception e) {
            log.error("Cryptographic signature verification exception: ", e);
            return false;
        }
    }
}