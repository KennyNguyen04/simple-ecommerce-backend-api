package com.hoangdung.ecom_api.controller;

import com.hoangdung.ecom_api.dto.AuthRequestDTO;
import com.hoangdung.ecom_api.dto.AuthResponseDTO;
import com.hoangdung.ecom_api.entity.User;
import com.hoangdung.ecom_api.repository.UserRepository;
import com.hoangdung.ecom_api.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager; // Người kiểm tra mật khẩu

    @Autowired
    private JwtUtil jwtUtil; // Máy in thẻ JWT

    @Autowired
    private UserRepository userRepository; // Thủ kho User

    @Autowired
    private PasswordEncoder passwordEncoder; // Máy mã hóa mật khẩu

    // 1. API Đăng ký tài khoản
    @PostMapping("/register")
    public User register(@RequestBody User user) {
        // TUYỆT ĐỐI KHÔNG lưu mật khẩu thô. Phải băm (hash) nó ra trước khi lưu!
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Mặc định khách đăng ký sẽ có quyền là ROLE_USER
        user.setRole("ROLE_USER");

        return userRepository.save(user);
    }

    // 2. API Đăng nhập và nhận Thẻ JWT
    @PostMapping("/login")
    public AuthResponseDTO login(@RequestBody AuthRequestDTO authRequest) throws Exception {
        try {
            // Nhờ Security kiểm tra xem username và password có khớp trong DB không
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
            );
        } catch (Exception e) {
            throw new Exception("Sai tên đăng nhập hoặc mật khẩu!");
        }

        // Nếu đi qua được bước trên (không bị văng lỗi), tức là đăng nhập thành công.
        // Gọi máy in thẻ in ra 1 cái JWT
        String jwt = jwtUtil.generateToken(authRequest.getUsername());

        // Trả thẻ về cho Client
        return new AuthResponseDTO(jwt);
    }
}