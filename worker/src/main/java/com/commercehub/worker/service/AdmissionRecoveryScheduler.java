package com.commercehub.worker.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdmissionRecoveryScheduler {

    private final StringRedisTemplate redisTemplate;

    @Scheduled(fixedDelay = 5000)
    public void recover() {

        if ( redisTemplate.opsForValue().get("waiting:state:testuser") != null ) {

            log.info("입장권 장애 복구 전 Redis 상태");

            log.info("jwt Registry : {}", redisTemplate.opsForValue().get("waiting:jwt:testuser"));
            log.info("사용자 상태 : {}", redisTemplate.opsForValue().get("waiting:state:testuser"));
            log.info("jwt 만료시간 : {}", redisTemplate.opsForZSet().score("waiting:admitted", "testuser"));
            log.info("jwt 발급시간 : {}", redisTemplate.opsForZSet().score("waiting:issuing", "testuser"));
        }

        String script = """
                
                -- 1. 현재 시각 기준 30초 이상 경과한 사용자 조회
                local now = tonumber(redis.call('TIME')[1])
                local users = redis.call('ZRANGEBYSCORE', 'waiting:issuing', '-inf', now - 30)

                local recovered = 0

                for _, userId in ipairs(users) do
                    local stateKey = 'waiting:state:' .. userId
                    local retryKey = 'waiting:retry:' .. userId

                    -- 2. ISSUING 상태가 아니면 추적 목록에서 제거
                    if redis.call('GET', stateKey) ~= 'ISSUING' then
                        redis.call('ZREM', 'waiting:issuing', userId)
                    else
                        -- 3. 실패한 입장 처리 정보 정리
                        redis.call('ZREM', 'waiting:issuing', userId)
                        redis.call('ZREM', 'waiting:admitted', userId)
                        redis.call('DEL', 'waiting:jwt:' .. userId)

                        -- 4. 재시도 횟수 증가
                        local retryCount = redis.call('INCR', retryKey)

                        if retryCount <= 3 then
                            -- 5. 기존 대기번호로 대기열 복구
                            local score = redis.call('GET', 'waiting:score:' .. userId)

                            if score then
                                redis.call('ZADD', 'waiting:queue', score, userId)
                                redis.call('SET', stateKey, 'WAITING')

                                -- 6. 새로운 입장 이벤트 발행
                                redis.call('XADD', 'waiting:events', '*', 'type', 'ADMISSION_REQUESTED')

                                recovered = recovered + 1
                            else
                                redis.call('SET', stateKey, 'FAILED')
                            end
                        else
                            -- 7. 재시도 한도 초과 시 자동 복구 중단
                            redis.call('SET', stateKey, 'FAILED')
                            redis.call('DEL', 'waiting:score:' .. userId)
                        end
                    end
                end

                return recovered
                """;

        redisTemplate.execute(
                new DefaultRedisScript<>(script, Long.class),
                List.of()
        );

        if ( redisTemplate.opsForValue().get("waiting:state:testuser") != null ) {

            log.info("--------------------------------------------------");
            log.info("입장권 장애 복구 후 Redis 상태");

            log.info("jwt Registry : {}", redisTemplate.opsForValue().get("waiting:jwt:testuser"));
            log.info("사용자 상태 : {}", redisTemplate.opsForValue().get("waiting:state:testuser"));
            log.info("jwt 만료시간 : {}", redisTemplate.opsForZSet().score("waiting:admitted", "testuser"));
            log.info("jwt 발급시간 : {}", redisTemplate.opsForZSet().score("waiting:issuing", "testuser"));
        }

    }
}