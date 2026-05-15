package com.eaglebank.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey key;
    private final String issuer;
    private final Duration tokenTtl;

    public JwtService(
            @Value("${eaglebank.jwt.secret}") String base64Secret,
            @Value("${eaglebank.jwt.issuer}") String issuer,
            @Value("${eaglebank.jwt.expiry-minutes}") long expiryMinutes
    ) {

        this.key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(base64Secret));
        this.issuer = issuer;
        this.tokenTtl = Duration.ofMinutes(expiryMinutes);
    }

    public String generateToken(String userId, String email) {

        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(issuer)
                .subject(userId)
                .claim("email", email)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(tokenTtl)))
                .signWith(key)
                .compact();
    }

    public Claims parse(String token) {

        return Jwts.parser()
                .verifyWith(key)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getTokenTtlSeconds() {
        return tokenTtl.toSeconds();
    }
}
