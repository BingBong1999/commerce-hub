package com.commercehub.order.config;

import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.io.InputStream;
import java.security.interfaces.RSAPublicKey;

@Configuration
public class AdmissionJwtDecoderConfig {


    @Bean("admissionJwtDecoder")
    public JwtDecoder admissionJwtDecoder(@Value("${jwt.admission-jwt-public-key-path}") Resource resource) throws Exception {

        try (InputStream is = resource.getInputStream()) {
            RSAPublicKey publicKey = RsaKeyConverters.x509().convert(is);
            return NimbusJwtDecoder.withPublicKey(publicKey).build();
        }
    }

}