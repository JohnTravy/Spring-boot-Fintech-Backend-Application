package com.travy.SpringRestAPI.Provider;

import java.time.LocalDateTime;

public interface PaymentProvider {
    boolean verifySignature(String payload, String signature);
    String extractEventType(String payload) throws Exception;
    String extractStatus(String payload) throws Exception; // NEW: Forces providers to check actual status
    String extractReference(String payload) throws Exception;
    Long extractPaymentId(String payload) throws Exception;
    Long extractTransactionId(String payload) throws Exception;
    LocalDateTime extractPaidAt(String payload) throws Exception;
}