package com.hoangdung.ecom_api.repository;

import com.hoangdung.ecom_api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Boot sẽ tự động viết câu lệnh SQL: SELECT * FROM users WHERE username = ?
    Optional<User> findByUsername(String username);
}