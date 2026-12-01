package com.dataflow.security;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {
    private static final long EXPIRATION_MILLIS = 60_000;

    @Test
    void rejectsMissingSecretWithoutIncludingSecretInError() {
        assertInvalidSecret(null);
        assertInvalidSecret("");
        assertInvalidSecret("   ");
    }

    @Test
    void rejectsSecretThatIsNotBase64() {
        assertInvalidSecret("not-a-base64-secret");
    }

    @Test
    void rejectsBase64SecretWithIncorrectKeyLength() {
        assertInvalidSecret(encodedKey(47));
        assertInvalidSecret(encodedKey(49));
    }

    @Test
    void acceptsFortyEightByteKeyAndUsesHs384() throws Exception {
        JwtService jwtService = new JwtService(encodedKey(48), EXPIRATION_MILLIS);

        String token = jwtService.generateToken("user@example.com");
        String header = new String(
                Base64.getUrlDecoder().decode(token.split("\\.")[0]),
                StandardCharsets.UTF_8
        );

        assertTrue(header.contains("\"alg\":\"HS384\""));
        assertTrue(jwtService.isValid(token));
        assertEquals("user@example.com", jwtService.extractEmail(token));
    }

    private void assertInvalidSecret(String secret) {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> new JwtService(secret, EXPIRATION_MILLIS)
        );

        assertEquals(
                "JWT_SECRET must be Base64-encoded and decode to exactly 48 bytes for HS384",
                exception.getMessage()
        );
        assertFalse(secret != null && !secret.isEmpty() && exception.getMessage().contains(secret));
    }

    private String encodedKey(int length) {
        byte[] keyBytes = new byte[length];
        new SecureRandom().nextBytes(keyBytes);
        return Base64.getEncoder().encodeToString(keyBytes);
    }
}
