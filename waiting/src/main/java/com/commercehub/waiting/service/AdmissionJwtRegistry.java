package com.commercehub.waiting.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

// Worker가 Redis에 저장한 ADMISSION JWT를 조회하는 클래스
@Component
@RequiredArgsConstructor
public class AdmissionJwtRegistry {

    private final StringRedisTemplate redisTemplate;

    // 사용자별 JWT 조회
    public String get(String userId) {
        return redisTemplate.opsForValue().get("waiting:jwt:" + userId);
    }
}