
package com.commercehub.worker.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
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
            @Value("${jwt.admission-jwt-private-key-path}") Resource privateKeyResource,
            @Value("${jwt.admission-jwt-public-key-path}") Resource publicKeyResource
    ) throws Exception {

        RSAPrivateKey privateKey;
        try (InputStream is = privateKeyResource.getInputStream()) {
            privateKey = RsaKeyConverters.pkcs8().convert(is);
        }

        RSAPublicKey publicKey;
        try (InputStream is = publicKeyResource.getInputStream()) {
            publicKey = RsaKeyConverters.x509().convert(is);
        }

        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .build();

        return new NimbusJwtEncoder(
                new ImmutableJWKSet<>(new JWKSet(rsaKey))
        );
    }
}
