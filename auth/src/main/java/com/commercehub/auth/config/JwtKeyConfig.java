package com.commercehub.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * JWT 서명 및 검증에 필요한 RSA 키 설정 클래스
 */
@Configuration
public class JwtKeyConfig {

    /**
     * RSA 개인키 생성
     *
     * @param resource application.yml에 설정된 개인키 파일
     * @return RSA 개인키
     */
    @Bean
    public RSAPrivateKey privateKey(@Value("${jwt.auth-jwt-private-key-path}") Resource resource) throws Exception {

        // PEM 형식의 개인키 파일 읽기
        String pem = resource.getContentAsString(StandardCharsets.UTF_8);

        // PEM 헤더, 푸터 및 공백 제거
        String key = pem.replaceAll("-----BEGIN PRIVATE KEY-----|-----END PRIVATE KEY-----|\\s", "");
        byte[] decoded = Base64.getDecoder().decode(key);

        // PKCS#8 형식의 데이터를 RSA 개인키 객체로 변환
        return (RSAPrivateKey) KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(decoded));
    }

    /**
     * RSA 공개키 생성
     *
     * @param resource application.yml에 설정된 공개키 파일
     * @return RSA 공개키
     */
    @Bean
    public RSAPublicKey publicKey(@Value("${jwt.auth-jwt-public-key-path}") Resource resource) throws Exception {

        // PEM 형식의 공개키 파일 읽기
        String pem = resource.getContentAsString(StandardCharsets.UTF_8);

        // PEM 헤더, 푸터 및 공백 제거
        String key = pem.replaceAll("-----BEGIN PUBLIC KEY-----|-----END PUBLIC KEY-----|\\s", "");
        byte[] decoded = Base64.getDecoder().decode(key);

        // X.509 형식의 데이터를 RSA 공개키 객체로 변환
        return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(decoded));
    }
}