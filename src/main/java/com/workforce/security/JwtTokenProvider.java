package com.workforce.security;

import java.security.Key;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtTokenProvider {

    private static final Logger logger =
            LoggerFactory.getLogger(JwtTokenProvider.class);

    private final String JWT_SECRET = "secretkey123";
    private final Key key = Keys.secretKeyFor(SignatureAlgorithm.HS512);
    
    private final long JWT_EXPIRATION = 86400000; // 1 day

    public String generateToken(String username, String role) {
        try {
            Date now = new Date();
            Date expiryDate = new Date(now.getTime() + JWT_EXPIRATION);

            return Jwts.builder()
                    .setSubject(username)
                    .claim("role", role)
                    .setIssuedAt(now)
                    .setExpiration(expiryDate)
                    .signWith(key) // HS512 secure key
                    .compact();
        } catch (Exception e) {
            logger.error("Error while generating JWT token for user: {}", username, e);
            throw new RuntimeException("JWT generation failed");
        }
    }

    // Get username from JWT
    public String getUsernameFromJWT(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
        } catch (JwtException e) {
            logger.error("Invalid JWT token: {}", token, e);
            throw new RuntimeException("Invalid JWT token");
        }
    }

    // Validate JWT token
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            logger.error("JWT validation failed: {}", token, e);
        }
        return false;
    }
}
