package com.auth.app.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;
import com.auth.app.config.JwtProperties;
import com.auth.app.model.User;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtUtil {
    private final JwtProperties jwtProperties;
    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        secretKey = Keys.hmacShaKeyFor(
                jwtProperties.getJwtSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(User u) {
        Date now = new Date();
        String accessToken = Jwts.builder().subject(Long.toString(u.getId()))
                .issuedAt(now)
                .signWith(secretKey)
                .expiration(new Date(now.getTime() + jwtProperties.getAccessTokenExpiration()))
                .claim("type", "accessToken")
                .compact();
        return accessToken;
    }

    public String generateRefreshToken(User u) {
        Date now = new Date();
        String refreshToken = Jwts.builder().subject(Long.toString(u.getId()))
                .issuedAt(now)
                .signWith(secretKey)
                .expiration(new Date(now.getTime() + jwtProperties.getRefreshTokenExpiration()))
                .claim("type", "refreshToken")
                .compact();
        return refreshToken;
    }

}
