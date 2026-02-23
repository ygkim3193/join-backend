package com.example.joinbackend.adapter.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Collection;
import java.util.Date;
import java.util.List;

@Component
public class JwtTokenProvider {

    @Value(value = "${jwt.secret}")
    private String secretKey;  // 이건 Base64 인코딩된 문자열이라 가정

    @Value(value = "${jwt.access.expiration}")
    private long accessTokenValidityMs;

    private SecretKey key;

    @PostConstruct
    public void init() {
        // Base64로 인코딩된 secretKey 문자열을 디코딩해서 SecretKey 객체 생성
        byte[] keyBytes = Base64.getDecoder().decode(secretKey);
        this.key = Keys.hmacShaKeyFor(keyBytes);
    }

    public String createAccessToken(String username, Collection<? extends GrantedAuthority> roles) {
        Claims claims = Jwts.claims()
                .subject(username)
                .add("roles",
                        roles.stream()
                                .map(GrantedAuthority::getAuthority)
                                .toList())
                .build();

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + accessTokenValidityMs);

        return Jwts.builder()
                .claims(claims)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)  // key 만 넘기면 jjwt가 적절한 알고리즘을 선택
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            // 서명 검증을 위한 파서 구성
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);
            // parse가 예외 없이 통과하면 유효한 토큰
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            // 만료, 위조 등 예외 발생 시 false 반환
            return false;
        }
    }

    public String getUsernameFromToken(String token) {
        Jws<Claims> jws = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token);
        return jws.getPayload().getSubject();
    }

    @SuppressWarnings("unchecked")
    public List<String> getRolesFromToken(String token) {
        Jws<Claims> jws = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token);
        Claims claims = jws.getPayload();
        return claims.get("roles", List.class);
    }
}
