package com.commercehub.worker.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

// 만료된 입장권을 정리하고 빈자리가 발생하면 다음 대기자 입장을 요청하는 스케줄러
@Component
@EnableScheduling
@RequiredArgsConstructor
public class AdmissionExpirationScheduler {

    private final StringRedisTemplate redisTemplate;

    // 이전 작업 완료 후 5초마다 만료된 입장권 정리
    @Scheduled(fixedDelay = 5000)
    public void cleanup() {

        String script = """
                -- 1. Redis 서버의 현재 시각 조회 (Unix Timestamp, 초 단위)
                local now = tonumber(redis.call('TIME')[1])

                -- 2. JWT 만료 시각이 현재 시각 이하인 사용자 조회
                local users = redis.call(
                    'ZRANGEBYSCORE', 'waiting:admitted', '-inf', now
                )

                -- 3. 만료된 사용자들을 순회하며 입장 정보 정리
                for _, userId in ipairs(users) do

                    -- 3-1. 입장 인원 ZSET에서 제거하여 슬롯 반환
                    redis.call('ZREM', 'waiting:admitted', userId)

                    -- 3-2. Redis에 저장된 JWT 삭제
                    redis.call('DEL', 'waiting:jwt:' .. userId)

                    -- 3-3. 사용자 상태를 EXPIRED로 변경 (1시간 유지)
                    redis.call('DEL', 'waiting:state:' .. userId)
                end

                -- 4. 만료된 사용자가 있고 대기 중인 사용자도 있는지 확인
                if #users > 0 and redis.call('ZCARD', 'waiting:queue') > 0 then

                    -- 5. Redis Stream에 이벤트를 발행하여 Worker의 입장 처리 요청
                    redis.call(
                        'XADD', 'waiting:events', '*',
                        'type', 'ADMISSION_REQUESTED'
                    )
                end

                -- 6. 정리한 사용자 수 반환
                return #users
                """;

        redisTemplate.execute(
                new DefaultRedisScript<>(script, Long.class),
                List.of()
        );
    }
}