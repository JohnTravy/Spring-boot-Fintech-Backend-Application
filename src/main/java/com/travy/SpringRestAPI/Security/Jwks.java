package com.travy.SpringRestAPI.Security;

import java.security.KeyPair;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.UUID;

import com.nimbusds.jose.jwk.RSAKey;
import com.travy.SpringRestAPI.Utils.PemUtils;

public class Jwks {

    // Path relative to src/main/resources
    private static final String KEY_FILE = "Keys/rsa_key.pem";

    private Jwks() {}

    public static RSAKey generateOrLoadRsaKey() {
        try {
            // Load existing key from PEM
            KeyPair keyPair = PemUtils.loadRsaKeyFromPem(KEY_FILE);

            RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
            RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();

            return new RSAKey.Builder(publicKey)
                    .privateKey(privateKey)
                    .keyID(UUID.randomUUID().toString())
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Failed to load RSA key from PEM", e);
        }
    }
}
