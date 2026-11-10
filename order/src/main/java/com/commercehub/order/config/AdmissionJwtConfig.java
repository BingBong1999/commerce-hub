package com.commercehub.order.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.interfaces.RSAPublicKey;

@Configuration
public class AdmissionJwtConfig {

    @Bean("admissionJwtDecoder")
    public JwtDecoder admissionJwtDecoder(@Value("${jwt.admission-public-key-path}") String path) throws Exception {
        try (var is = Files.newInputStream(Path.of(path))) {
            RSAPublicKey publicKey = RsaKeyConverters.x509().convert(is);
            return NimbusJwtDecoder.withPublicKey(publicKey).build();
        }
    }

    @Bean("authJwtDecoder")
    public JwtDecoder authJwtDecoder(@Value("${jwt.auth-public-key-path}") String path) throws Exception {
        try (var is = Files.newInputStream(Path.of(path))) {
            RSAPublicKey publicKey = RsaKeyConverters.x509().convert(is);
            return NimbusJwtDecoder.withPublicKey(publicKey).build();
        }
    }
}