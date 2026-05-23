package com.travy.SpringRestAPI.Utils;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.stream.Collectors;

import org.springframework.core.io.ClassPathResource;

public class PemUtils {

    private static String extractKey(String pemContent, String beginMarker, String endMarker) {
        int beginIndex = pemContent.indexOf(beginMarker);
        int endIndex = pemContent.indexOf(endMarker);
        if (beginIndex < 0 || endIndex < 0) {
            throw new IllegalArgumentException("PEM content is missing " + beginMarker + " or " + endMarker);
        }
        return pemContent.substring(beginIndex + beginMarker.length(), endIndex).replaceAll("\\s+", "");
    }

    public static String readPemFile(String resourcePath) throws Exception {
        try (InputStream is = new ClassPathResource(resourcePath).getInputStream();
             BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            return br.lines().collect(Collectors.joining("\n"));
        }
    }

    public static PrivateKey getPrivateKeyFromResource(String resourcePath) throws Exception {
        String pem = readPemFile(resourcePath);
        String privateKeyPEM = extractKey(pem, "-----BEGIN PRIVATE KEY-----", "-----END PRIVATE KEY-----");

        byte[] decoded = Base64.getDecoder().decode(privateKeyPEM);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decoded);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return kf.generatePrivate(keySpec);
    }

    public static PublicKey getPublicKeyFromResource(String resourcePath) throws Exception {
        String pem = readPemFile(resourcePath);
        String publicKeyPEM = extractKey(pem, "-----BEGIN PUBLIC KEY-----", "-----END PUBLIC KEY-----");

        byte[] decoded = Base64.getDecoder().decode(publicKeyPEM);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decoded);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return kf.generatePublic(keySpec);
    }

    public static KeyPair loadRsaKeyFromPem(String resourcePath) throws Exception {
        PrivateKey privateKey = getPrivateKeyFromResource(resourcePath);
        PublicKey publicKey = getPublicKeyFromResource(resourcePath);
        return new KeyPair(publicKey, privateKey);
    }
}
