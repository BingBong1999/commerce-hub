package com.commercehub.auth.controller;

import lombok.RequiredArgsConstructor;
import com.commercehub.auth.dto.LoginRequest;
import com.commercehub.auth.service.JwtTokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 사용자 로그인 API
 *
 * 1. 클라이언트로부터 ID/PW 수신
 * 2. Spring Security를 통해 사용자 인증
 * 3. 인증 성공 시 JWT 발급
 * 4. 클라이언트에 JWT 반환
 *
 * 현재는 JWT 발급 확인을 위해 응답 본문으로 전달한다.
 * 이후 HttpOnly 쿠키 방식으로 변경할 예정이다.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest request) {

        /*
        * 사용자 ID/PW 인증 절차
        *
        * Spring security 내부 -> loadUserByUserName 호출 -> 사용자 정보 반환 -> passwordEncoder.matches() 호출 -> PW 해시 비교
        *
        * */
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.userId(), request.password())
        );

        String userId = authentication.getName();
        String token = jwtTokenService.createAccessToken(userId, "USER");

        return ResponseEntity.ok(Map.of("accessToken", token));
    }
}