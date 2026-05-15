package com.timeletter.security;

import com.timeletter.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

@Component
public class JwtService {

    private final SecretKey key;
    private final int expirationDays;

    public JwtService(AppProperties props) {
        try {
            byte[] keyBytes =
                    MessageDigest.getInstance("SHA-256")
                            .digest(props.getJwt().getSecret().getBytes(StandardCharsets.UTF_8));
            this.key = Keys.hmacShaKeyFor(keyBytes);
        } catch (Exception e) {
            throw new IllegalStateException("Init JWT key failed", e);
        }
        this.expirationDays = props.getJwt().getExpirationDays();
    }

    public String createToken(Long userId) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(expirationDays * 86400L);
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key)
                .compact();
    }

    public Long parseUserId(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return Long.parseLong(claims.getSubject());
    }
}
