package com.commercehub.auth;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 로그인 테스트용 비밀번호 해시 생성
 *
 */
public class PasswordHashTest {

    @Test
    void generatePasswordHash() {

        String password = "test1234";
        String hash = new BCryptPasswordEncoder().encode(password);

        System.out.println("BCrypt Hash: " + hash);
    }
}