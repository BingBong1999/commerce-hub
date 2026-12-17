package com.commercehub.auth.service;

import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * JWT 액세스 토큰 발급 서비스
 *
 * 1. 사용자 ID와 권한 저장
 * 2. 토큰 발급 시간과 만료 시간 설정
 * 3. RSA 개인키로 서명
 * 4. 서명된 JWT 문자열 반환
 */
@Service
public class JwtTokenService {

    private final JwtEncoder jwtEncoder;

    public JwtTokenService(RSAPublicKey publicKey, RSAPrivateKey privateKey) {
        this.jwtEncoder = NimbusJwtEncoder.withKeyPair(publicKey, privateKey).build();
    }

    public String createAccessToken(String userId, String role) {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("auth-service")
                .subject(userId)
                .issuedAt(now)
                .expiresAt(now.plus(30, ChronoUnit.MINUTES))
                .claim("role", role)
                .claim("type", "AUTH")
                .build();

        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}