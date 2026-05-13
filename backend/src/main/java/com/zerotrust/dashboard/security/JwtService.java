package com.zerotrust.dashboard.security;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;
@Service
public class JwtService {
    @Value("${app.jwt.secret}") private String secret;
    @Value("${app.jwt.expiration-ms}") private long expirationMs;
    private SecretKey key(){ return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); }
    public String generateToken(UserDetails userDetails){
        Date now = new Date();
        return Jwts.builder().subject(userDetails.getUsername()).issuedAt(now)
            .expiration(new Date(now.getTime()+expirationMs)).signWith(key()).compact();
    }
    public String extractUsername(String token){
        return Jwts.parser().verifyWith(key()).build().parseSignedClaims(token).getPayload().getSubject();
    }
    public boolean isValid(String token, UserDetails userDetails){
        return extractUsername(token).equals(userDetails.getUsername());
    }
}
