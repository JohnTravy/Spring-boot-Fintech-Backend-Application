package com.travy.SpringRestAPI.Provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Component("paystackProvider")
public class PaystackProvider implements PaymentProvider {

    @Value("${paystack.secret.key}")
    private String paystackSecretKey;

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public boolean verifySignature(String payload, String signature) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            SecretKeySpec keySpec = new SecretKeySpec(paystackSecretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            mac.init(keySpec);
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            String computed = sb.toString();
            
            if (computed == null || signature == null || computed.length() != signature.length()) return false;
            int result = 0;
            for (int i = 0; i < computed.length(); i++) result |= computed.charAt(i) ^ signature.charAt(i);
            return result == 0;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String extractEventType(String payload) throws Exception {
        return mapper.readTree(payload).path("event").asText();
    }

    @Override
    public String extractStatus(String payload) throws Exception {
        return mapper.readTree(payload).path("data").path("status").asText();
    }

    @Override
    public String extractReference(String payload) throws Exception {
        return mapper.readTree(payload).path("data").path("reference").asText(null);
    }

    @Override
    public Long extractPaymentId(String payload) throws Exception {
        JsonNode metadata = mapper.readTree(payload).path("data").path("metadata");
        if (metadata.isMissingNode() || metadata.path("payment_id").isMissingNode()) {
            throw new RuntimeException("Missing payment_id in Paystack metadata");
        }
        return metadata.path("payment_id").asLong();
    }

    @Override
    public Long extractTransactionId(String payload) throws Exception {
        return mapper.readTree(payload).path("data").path("id").asLong();
    }

    @Override
    public LocalDateTime extractPaidAt(String payload) throws Exception {
        String paidAt = mapper.readTree(payload).path("data").path("paid_at").asText(null);
        return paidAt != null ? OffsetDateTime.parse(paidAt).toLocalDateTime() : null;
    }
}