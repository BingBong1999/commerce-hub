package com.commercehub.waiting.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.interfaces.RSAPublicKey;

@Configuration
public class AuthJwtDecoderConfig {

    /* 로그인 JWT 검증 도구 -> Bean으로 등록된 jwtDecoder는 securityFilterChain에서 서명을 검증되는 데 사용 */
    @Bean
    public JwtDecoder jwtDecoder(@Value("${jwt.auth-jwt-public-key-path}") Resource resource) throws Exception {
        try (InputStream is = resource.getInputStream()) {
            RSAPublicKey publicKey = RsaKeyConverters.x509().convert(is);
            return NimbusJwtDecoder.withPublicKey(publicKey).build();
        }
    }
}