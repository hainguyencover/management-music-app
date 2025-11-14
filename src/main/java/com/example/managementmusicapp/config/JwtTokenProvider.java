package com.example.managementmusicapp.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtTokenProvider {

    private static final Logger logger = LoggerFactory.getLogger(JwtTokenProvider.class);

    private final SecretKey jwtSecretKey; // Chìa khóa bí mật (đã mã hóa)
    private final int jwtExpirationInMs; // Thời gian hết hạn

    // Constructor: Đọc 'jwt.secret' từ properties và tạo Key
    public JwtTokenProvider(@Value("${jwt.secret}") String jwtSecret,
                            @Value("${jwt.expiration}") int jwtExpirationInMs) {
        this.jwtSecretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes());
        this.jwtExpirationInMs = jwtExpirationInMs;
    }

    /**
     * 1. Tạo JWT Token từ thông tin Authentication (sau khi login thành công)
     */
    public String generateToken(Authentication authentication) {
        // Lấy tên username của user đã login
        String username = authentication.getName();
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationInMs);

        // Tạo token
        return Jwts.builder()
                .setSubject(username) // Set username làm "chủ" của token
                .setIssuedAt(now) // Thời điểm phát hành
                .setExpiration(expiryDate) // Thời điểm hết hạn
                .signWith(jwtSecretKey, SignatureAlgorithm.HS512) // Ký với Key và thuật toán
                .compact(); // Build
    }

    /**
     * 2. Lấy username từ JWT Token
     */
    public String getUsernameFromJWT(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(jwtSecretKey) // Cung cấp Key để giải mã
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getSubject(); // Lấy lại username
    }

    /**
     * 3. Validate (Xác thực) JWT Token
     */
    public boolean validateToken(String authToken) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(jwtSecretKey)
                    .build()
                    .parseClaimsJws(authToken);
            return true; // Nếu giải mã thành công, token hợp lệ
        } catch (SignatureException ex) {
            logger.error("Invalid JWT signature");
        } catch (MalformedJwtException ex) {
            logger.error("Invalid JWT token");
        } catch (ExpiredJwtException ex) {
            logger.error("Expired JWT token");
        } catch (UnsupportedJwtException ex) {
            logger.error("Unsupported JWT token");
        } catch (IllegalArgumentException ex) {
            logger.error("JWT claims string is empty.");
        }
        return false;
    }
}
