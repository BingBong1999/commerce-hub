package com.commercehub.order.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;

@Service
public class AdmissionTokenValidator {

    private final JwtDecoder jwtDecoder;

    public AdmissionTokenValidator(@Qualifier("admissionJwtDecoder") JwtDecoder jwtDecoder) {
        this.jwtDecoder = jwtDecoder;
    }

    public boolean validate(String token, String userId) {
        Jwt jwt = jwtDecoder.decode(token);

        return "ADMISSION".equals(jwt.getClaimAsString("type"))
                && userId.equals(jwt.getSubject());
    }
}