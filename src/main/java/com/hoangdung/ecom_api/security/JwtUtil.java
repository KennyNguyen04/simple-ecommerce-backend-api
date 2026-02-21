package com.hoangdung.ecom_api.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    // Khóa bí mật dùng để đóng dấu giáp lai lên Thẻ (Tuyệt đối không để lộ)
    private static final Key SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    // Thẻ có hạn sử dụng là 1 ngày (86400000 mili giây)
    private static final long EXPIRATION_TIME = 86400000;

    // 1. Hàm tạo Thẻ căn cước (Token) khi đăng nhập thành công
    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username) // Tên người sở hữu thẻ
                .setIssuedAt(new Date()) // Ngày cấp
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // Ngày hết hạn
                .signWith(SECRET_KEY) // Đóng dấu đỏ bằng Khóa bí mật
                .compact();
    }

    // 2. Hàm đọc Tên người dùng từ cái Thẻ
    public String extractUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    // 3. Hàm kiểm tra Thẻ có hợp lệ và còn hạn không
    public boolean isTokenValid(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(SECRET_KEY).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false; // Thẻ giả hoặc đã hết hạn
        }
    }
}