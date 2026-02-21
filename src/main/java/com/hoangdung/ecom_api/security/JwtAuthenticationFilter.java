package com.hoangdung.ecom_api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Lấy Thẻ từ tay khách (Đọc Header "Authorization" từ request)
        final String authorizationHeader = request.getHeader("Authorization");

        String username = null;
        String jwt = null;

        // 2. Kiểm tra xem khách có đưa thẻ không, và thẻ có đúng chuẩn "Bearer " không
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7); // Cắt bỏ 7 chữ cái "Bearer " để lấy đúng cái mã thẻ
            try {
                username = jwtUtil.extractUsername(jwt); // Đọc tên khách từ thẻ
            } catch (Exception e) {
                System.out.println("Lỗi: Thẻ không hợp lệ hoặc đã hết hạn!");
            }
        }

        // 3. Nếu đọc được tên khách và hệ thống chưa ghi nhận khách này đang online
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Mở Sổ Nam Tào (DB) ra kiểm tra xem có đúng là có ông khách này không
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

            // 4. Máy quét báo Thẻ thật và còn hạn
            if (jwtUtil.isTokenValid(jwt)) {

                // 5. Cấp giấy thông hành (Tạo Authentication Token)
                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 6. Thông báo cho toàn bộ hệ thống biết: "Khách VIP đã vào tòa nhà!"
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
        }

        // 7. Dù có thẻ hay không có thẻ, vẫn mở cổng cho đi tiếp (Nếu không có thẻ, Lễ tân bên trong sẽ tự động đuổi ra sau)
        filterChain.doFilter(request, response);
    }
}