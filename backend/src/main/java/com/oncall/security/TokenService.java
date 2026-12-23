package com.oncall.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oncall.model.Role;
import com.oncall.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

/**
 * Simple HMAC-SHA256 signed token service (JWT-style headerless token) with zero extra libraries.
 * Format: base64url(jsonPayload).base64url(hmacSha256Signature)
 */
@Service
public class TokenService {

    public record TokenClaims(Long userId, String email, Role role, long expiresAtEpochSec) {}

    private static final String HMAC_ALGO = "HmacSHA256";
    private final byte[] secretBytes;
    private final long expirationSeconds;
    private final ObjectMapper objectMapper;

    public TokenService(
            @Value("${app.auth.secret:oncall-garage-college-project-secret-key-2026}") String secret,
            @Value("${app.auth.expiration-hours:24}") long expirationHours,
            ObjectMapper objectMapper) {
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationSeconds = expirationHours * 3600;
        this.objectMapper = objectMapper;
    }

    public String generateToken(User user) {
        try {
            long exp = Instant.now().getEpochSecond() + expirationSeconds;
            TokenClaims claims = new TokenClaims(user.getId(), user.getEmail(), user.getRole(), exp);
            String json = objectMapper.writeValueAsString(claims);
            String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(json.getBytes(StandardCharsets.UTF_8));
            String signature = sign(encodedPayload);
            return encodedPayload + "." + signature;
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to generate auth token", ex);
        }
    }

    public Optional<TokenClaims> parseAndVerify(String token) {
        try {
            if (token == null || !token.contains(".")) {
                return Optional.empty();
            }
            String[] parts = token.split("\\.", 2);
            String encodedPayload = parts[0];
            String providedSig = parts[1];
            String expectedSig = sign(encodedPayload);

            if (!MessageDigest.isEqual(
                    providedSig.getBytes(StandardCharsets.UTF_8),
                    expectedSig.getBytes(StandardCharsets.UTF_8))) {
                return Optional.empty();
            }

            byte[] decoded = Base64.getUrlDecoder().decode(encodedPayload);
            TokenClaims claims = objectMapper.readValue(decoded, TokenClaims.class);

            if (claims.expiresAtEpochSec() < Instant.now().getEpochSecond()) {
                return Optional.empty();
            }
            return Optional.of(claims);
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    private String sign(String data) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALGO);
        mac.init(new SecretKeySpec(secretBytes, HMAC_ALGO));
        byte[] sigBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(sigBytes);
    }
}
