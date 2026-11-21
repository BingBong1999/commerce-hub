
package com.commercehub.worker.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.io.InputStream;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

@Configuration
public class AdmissionJwtConfig {

    @Bean
    public JwtEncoder jwtEncoder(
            @Value("${jwt.admission-private-key}") Resource privateKeyResource,
            @Value("${jwt.admission-public-key}") Resource publicKeyResource
    ) throws Exception {

        // 1. ADMISSION 개인키 읽기 (PKCS#8)
        RSAPrivateKey privateKey;
        try (InputStream is = privateKeyResource.getInputStream()) {
            privateKey = RsaKeyConverters.pkcs8().convert(is);
        }

        // 2. ADMISSION 공개키 읽기 (X.509)
        RSAPublicKey publicKey;
        try (InputStream is = publicKeyResource.getInputStream()) {
            publicKey = RsaKeyConverters.x509().convert(is);
        }

        // 3. RSA 키 쌍을 JWT 서명에 사용할 형태로 구성
        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .build();

        // 4. JWT 서명용 Encoder 생성
        return new NimbusJwtEncoder(
                new ImmutableJWKSet<>(new JWKSet(rsaKey))
        );
    }
}
