package com.travy.SpringRestAPI.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class PaystackClient {

    @Value("${paystack.secret.key}")
    private String paystackSecretKey;

    @Value("${paystack.base.url:https://api.paystack.co}")
    private String paystackBaseUrl;

    @Value("${paystack.callback.url}")
    private String paystackCallbackUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    public String initializeTransaction(String email, BigDecimal amount, String userId, String reference) {
        try {
            // Paystack requires the transaction value multiplied into kobo units (integer representation)
            int amountInKobo = amount.multiply(new BigDecimal("100")).intValue();

            Map<String, Object> payload = Map.of(
                    "email", email,
                    "amount", amountInKobo,
                    "reference", reference,
                    "callback_url", paystackCallbackUrl,
                    "metadata", Map.of("user_id", userId)
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(paystackSecretKey);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    paystackBaseUrl + "/transaction/initialize",
                    entity,
                    String.class
            );

            JsonNode root = mapper.readTree(response.getBody());
            String authorizationUrl = root.path("data").path("authorization_url").asText();

            if (authorizationUrl == null || authorizationUrl.isBlank()) {
                throw new RuntimeException("No authorization URL returned from Paystack API");
            }

            return authorizationUrl;

        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize Paystack payment infrastructure", e);
        }
    }

    public JsonNode verifyTransaction(String reference) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(paystackSecretKey);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    paystackBaseUrl + "/transaction/verify/" + reference,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            JsonNode root = mapper.readTree(response.getBody());
            JsonNode data = root.path("data");

            if (data.isMissingNode() || data.isNull()) {
                throw new RuntimeException("No operational data returned from Paystack for reference: " + reference);
            }

            return data;

        } catch (Exception e) {
            throw new RuntimeException("Failed to execute secure Paystack verification for reference: " + reference, e);
        }
    }
}