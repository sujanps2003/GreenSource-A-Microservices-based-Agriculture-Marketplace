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
	private static final String SECRET = "OurSuperSecureJwtSecretKeyForGreenSourceProjectCts_2025";


	private Key getSigningKey() {
	    return Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
	}



    public String extractUsername(String token) {
       
        return extractAllClaims(token).getSubject(); 
    }

    public String extractRole(String token) {
        return (String) extractAllClaims(token).get("role");
    }
    public Long extractUserId(String token) {
        //"sub"= farmerId
        return Long.parseLong(extractAllClaims(token).getSubject());
    }


    public boolean validateToken(String token) {
        try {
            return !extractAllClaims(token).getExpiration().before(new Date());
        } catch (Exception e) {
            
            return false;
        }
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey()) 
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}