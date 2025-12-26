package com.example.cardealer.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.stream.Collectors;

@Component
public class TokenProvider {
    private final String secret = "a-very-very-long-secret-key-that-is-at-least-64-bytes-long---yes!";
    private final SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    public String createToken(Authentication authentication) {
        String authority = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.joining());
        return Jwts.builder().subject(authentication.getName())
                .claim("authorities", authority)
                .expiration(Date.from(Instant.now().plus(Duration.ofHours(24))))
                .signWith(key, Jwts.SIG.HS512)
                .compact();
    }
    public Authentication parseToken(String token) {
        try{
            JwtParser jwtParser = Jwts.parser().verifyWith(key).build();
            Claims claims = jwtParser.parseSignedClaims(token).getPayload();
            GrantedAuthority authority = new SimpleGrantedAuthority((String) claims.get("authorities"));
            User principal = new User(claims.getSubject(), "", Collections.singletonList(authority));
            return new UsernamePasswordAuthenticationToken(principal, token, Collections.singletonList(authority));
        }catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }
}
