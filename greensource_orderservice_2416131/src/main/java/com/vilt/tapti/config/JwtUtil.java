package com.vilt.tapti.config; // Ensure this package is correct for each service

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    // This will load the secret from your application.yml/.properties file
    @Value("${jwt.secret}")
    private String SECRET_KEY;

    private Key key;
    
    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
    }

    public String extractUsername(String token) {
        // In the User service, the subject is the userId.
        // Assuming other services might need the username if it were present.
        // For now, let's keep it consistent with what the token actually contains.
        return extractAllClaims(token).getSubject(); // This will be the User ID as a String
    }

    public String extractRole(String token) {
        return (String) extractAllClaims(token).get("role");
    }

//    public boolean validateToken(String token) {
//        try {
//            return !extractAllClaims(token).getExpiration().before(new Date());
//        } catch (Exception e) {
//            // It's good practice to log the exception here
//            return false;
//        }
//    }
    public boolean validateToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            e.printStackTrace(); // log the issue
            return false;
        }
    }


    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}