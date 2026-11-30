package com.commercehub.worker.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class AdmissionRedisRepository {

    private final StringRedisTemplate redisTemplate;

    private static final String WAITING_QUEUE = "waiting:queue";
    private static final String ADMITTED_COUNT = "waiting:admitted:count";

    // 빈자리가 있으면 대기번호가 가장 빠른 사용자 1명을 입장 처리
    public String admit() {

        String script = """
                -- 1. 현재 입장 완료 인원 조회
                local count = redis.call('ZCARD', 'waiting:admitted')

                -- 2. 입장 완료 인원이 100명 이상이면 종료
                if count >= 100 then
                    return nil
                end

                -- 3. 대기열에서 대기순위가 가장 높은 사용자 조회
                local users = redis.call('ZRANGE', 'waiting:queue', 0, 0)

                if #users == 0 then
                    return nil
                end

                local userId = users[1]

                -- 4. 사용자 상태가 WAITING인지 확인
                local stateKey = 'waiting:state:' .. userId

                if redis.call('GET', stateKey) ~= 'WAITING' then
                    return nil
                end

                -- 5. 대기열에서 사용자 제거
                redis.call('ZREM', 'waiting:queue', userId)

                -- 6. 입장 완료 인원에 사용자 추가 ( JWT 발급 전에, Redis에 사용자를 등록해 Worker 간 입장 인원 정보를 공유하기 위함. )
                local now = redis.call('TIME')
                local expiresAt = tonumber(now[1]) + 600
                redis.call('ZADD', 'waiting:admitted', expiresAt, userId)

                -- 7. 사용자 상태를 ISSUING으로 변경
                redis.call('SET', stateKey, 'ISSUING')
                
                -- 8. 장애복구를 위한, 발급 시간 기록
                local now = redis.call('TIME')
                redis.call('ZADD', 'waiting:issuing', tonumber(now[1]), userId)

                -- 9. 입장 대상자 ID 반환
                return userId
                """;

        return redisTemplate.execute(
                new DefaultRedisScript<>(script, String.class),
                List.of()
        );
    }

    // 발급된 JWT를 Redis에 저장하고 사용자 상태를 ADMITTED로 변경
    public boolean saveAdmission(String userId, String token) {

        String script = """
                -- 1. JWT 발급 중인 사용자인지 확인
                if redis.call('GET', KEYS[1]) ~= 'ISSUING' then
                    return 0
                end

                -- 2. 발급된 JWT 저장 (TTL 600초)
                redis.call('SET', KEYS[2], ARGV[1], 'EX', 600)
                
                -- 3. 만료 시각을 ZSET에 저장
                local now = redis.call('TIME')
                local expiresAt = tonumber(now[1]) + 600
                redis.call('ZADD', 'waiting:admitted', expiresAt, ARGV[2])

                -- 4. 사용자 상태를 입장 완료로 변경
                redis.call('SET', KEYS[1], 'ADMITTED')
                
                -- 5. JWT 발급이 완료됐으므로 ISSUING 목록에서 제거
                redis.call('ZREM', 'waiting:issuing', ARGV[2])
                
                -- 6. JWT 발급 성공 시 재시도 기록 삭제
                redis.call('DEL', 'waiting:retry:' .. ARGV[2])

                return 1
                """;

        Long result = redisTemplate.execute(
                new DefaultRedisScript<>(script, Long.class),
                List.of("waiting:state:" + userId, "waiting:jwt:" + userId),
                token,
                userId
        );

        return Long.valueOf(1).equals(result);
    }

}