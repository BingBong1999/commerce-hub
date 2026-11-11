package com.commercehub.waiting.config.admission;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.converter.RsaKeyConverters;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.InputStream;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

@Configuration
public class JwtKeyConfig {

    /* Bean으로 등록된 privateKey, publicKey는 JwtEncoderConfig에 주입됨 */
    @Bean
    public RSAPrivateKey privateKey(@Value("${jwt.admission-jwt-private-key-path}") String path) throws Exception {
        try (InputStream is = Files.newInputStream(Path.of(path))) {
            return RsaKeyConverters.pkcs8().convert(is);
        }
    }

    @Bean
    public RSAPublicKey publicKey(@Value("${jwt.admission-jwt-public-key-path}") String path) throws Exception {
        try (InputStream is = Files.newInputStream(Path.of(path))) {
            return RsaKeyConverters.x509().convert(is);
        }
    }
}