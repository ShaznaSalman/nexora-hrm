package com.nexora.hrm.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

/** Issues and checks HMAC-SHA256 signed bearer tokens: base64url(payload).base64url(signature). */
@Service
public class TokenService {
    private static final Logger log = LoggerFactory.getLogger(TokenService.class);
    private static final Base64.Encoder ENC = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DEC = Base64.getUrlDecoder();
    private final ObjectMapper mapper = new ObjectMapper();
    private final byte[] secret;
    private final long ttlSeconds;

    public TokenService(@Value("${app.auth.secret:}") String secret,
                        @Value("${app.auth.require-secret:true}") boolean requireSecret,
                        @Value("${app.auth.token-ttl-hours:12}") long ttlHours) {
        if (secret == null || secret.isBlank()) {
            if (requireSecret) throw new IllegalStateException("Set AUTH_SECRET (at least 32 random characters) before starting in production");
            byte[] random = new byte[32];
            new SecureRandom().nextBytes(random);
            this.secret = random;
            log.warn("AUTH_SECRET not set: using a random signing key, so everyone is signed out when the server restarts.");
        } else {
            if (secret.length() < 32) throw new IllegalStateException("AUTH_SECRET must be at least 32 characters");
            this.secret = secret.getBytes(StandardCharsets.UTF_8);
        }
        this.ttlSeconds = ttlHours * 3600;
    }

    public String issue(AuthUser user) {
        try {
            Map<String, Object> claims = Map.of(
                    "sub", user.username(),
                    "name", user.fullName() == null ? "" : user.fullName(),
                    "role", user.role(),
                    "mcp", user.mustChangePassword(),
                    "exp", Instant.now().getEpochSecond() + ttlSeconds);
            String payload = ENC.encodeToString(mapper.writeValueAsBytes(claims));
            return payload + "." + ENC.encodeToString(sign(payload));
        } catch (Exception e) {
            throw new IllegalStateException("Could not issue token", e);
        }
    }

