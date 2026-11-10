package com.commercehub.waiting.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.interfaces.RSAPublicKey;

@Configuration
public class SecurityConfig {

    /* HTTP 요청에 적용할 보안 규칙 설정 */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // 세션 비활성화
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/waiting/capacity").permitAll() // 로그인 없이 적용 가능
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> {})) // JWT decoder로 서명 검증
                .build();
    }

    /* 로그인 JWT 검증 도구 -> Bean으로 등록된 jwtDecoder는 securityFilterCahin에서 서명을 검증되는 데 사용 */
    @Bean
    public JwtDecoder jwtDecoder(@Value("${jwt.auth-public-key-path}") String path) throws Exception {
        try (var is = Files.newInputStream(Path.of(path))) {
            RSAPublicKey publicKey = RsaKeyConverters.x509().convert(is);
            return NimbusJwtDecoder.withPublicKey(publicKey).build();
        }
    }
}