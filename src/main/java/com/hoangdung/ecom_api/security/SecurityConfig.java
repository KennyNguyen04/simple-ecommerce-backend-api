package com.hoangdung.ecom_api.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration // Đánh dấu đây là file cấu hình hệ thống
@EnableWebSecurity // Bật tính năng bảo mật web
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter; // Gọi bác bảo vệ ra

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Tắt bảo vệ CSRF (Không cần thiết với REST API)

                // BẮT ĐẦU PHÂN QUYỀN CÁC ĐƯỜNG DẪN (URL)
                .authorizeHttpRequests(auth -> auth
                        // 1. Các API xác thực (Đăng ký/Đăng nhập) -> Ai cũng vào được (permitAll)
                        .requestMatchers("/api/auth/**").permitAll()

                        // 2. Các API Lấy dữ liệu (GET) Sản phẩm, Danh mục -> Ai cũng xem được
                        .requestMatchers(HttpMethod.GET, "/api/products/**", "/api/categories/**").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                        // 3. TẤT CẢ các API còn lại (Đặt hàng, Thêm sản phẩm...) -> Bắt buộc phải có thẻ JWT
                        .anyRequest().authenticated()
                )

                // Cấu hình không lưu trạng thái phiên làm việc (Stateless) vì chúng ta xài JWT
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Yêu cầu Spring Security: "Hãy xếp bác bảo vệ của tôi đứng TRƯỚC bác bảo vệ mặc định của anh"
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ---------------------------------------------------------------------
    // CÁC CÔNG CỤ HỖ TRỢ BỔ SUNG
    // ---------------------------------------------------------------------

    // Cỗ máy mã hóa mật khẩu cực mạnh (BCrypt) để không lưu mật khẩu thô xuống DB
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Quản lý việc đối chiếu tài khoản/mật khẩu khi người dùng đăng nhập
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}