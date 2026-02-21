package com.hoangdung.ecom_api.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password; // Chúng ta sẽ KHÔNG lưu mật khẩu gốc, mà sẽ mã hóa nó

    private String email;

    private String role; // Phân quyền: Sẽ lưu chữ "ROLE_USER" hoặc "ROLE_ADMIN"
}