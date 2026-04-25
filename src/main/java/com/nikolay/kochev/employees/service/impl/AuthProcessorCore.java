package com.nikolay.kochev.employees.service.impl;

import com.nikolay.kochev.employees.dto.auth.LoginProcessInput;
import com.nikolay.kochev.employees.exception.InvalidCredentialsException;
import com.nikolay.kochev.employees.service.AuthProcessor;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
public class AuthProcessorCore implements AuthProcessor {

    private static final String USER = "admin";
    private static final String PASS = "1234";
    @Value("${jwt.secret}")
    private String jwtSecret;
    @Value("${jwt.ttl.minutes:30}")
    private long jwtTtlMinutes;

    @Override
    public String login(LoginProcessInput input) {
        if (!USER.equals(input.getUsername()) || !PASS.equals(input.getPassword())) {
            throw new InvalidCredentialsException();
        }

        long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);
        long expMillis = nowMillis + TimeUnit.MINUTES.toMillis(jwtTtlMinutes);
        Date exp = new Date(expMillis);

        Key key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));

        return Jwts.builder()
                .setSubject(input.getUsername())
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    @Override
    public boolean isValidToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();

        String username = claims.getSubject();
        Date expiration = claims.getExpiration();
        return USER.equals(username) && expiration.after(new Date());
    }

    @Override
    public boolean isValidTokenSignature(String token) {
        Key key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}

