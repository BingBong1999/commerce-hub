
package com.commercehub.waiting.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Repository;

import java.util.List;

// Redis 대기열 등록 및 입장 완료를 원자적으로 처리하는 클래스
@Repository
@RequiredArgsConstructor
public class WaitingRedisRepository {

    private final StringRedisTemplate redisTemplate;

    private static final String WAITING_QUEUE = "waiting:queue";
    private static final String WAITING_SEQUENCE = "waiting:sequence";
    private static final String ADMITTED_COUNT = "waiting:admitted:count";
    private static final String WAITING_EVENTS = "waiting:events";

    // 대기 등록 및 입장 처리 이벤트 발행
    public boolean register(String userId) {

        String script = """
                -- 1. 사용자 상태 확인
                local state = redis.call('GET', KEYS[4])

                -- 2. 이미 대기 중이거나 입장 중이면 중복 등록 차단
                if state == 'WAITING' or state == 'ISSUING' or state == 'ADMITTED' then
                    return 0
                end

                -- 3. 대기번호 생성
                local score = redis.call('INCR', KEYS[2])

                -- 4. Sorted Set에 사용자 등록
                redis.call('ZADD', KEYS[1], score, ARGV[1])

                -- 5. 사용자 상태 및 대기번호 저장
                redis.call('SET', KEYS[4], 'WAITING')
                redis.call('SET', KEYS[5], score)

                -- 6. Redis Stream에 입장 처리 이벤트 발행
                redis.call('XADD', KEYS[3], '*', 'type', 'ADMISSION_REQUESTED')

                return 1
                """;

        Long result = redisTemplate.execute(
                new DefaultRedisScript<>(script, Long.class),
                List.of(
                        WAITING_QUEUE,
                        WAITING_SEQUENCE,
                        WAITING_EVENTS,
                        "waiting:state:" + userId,
                        "waiting:score:" + userId
                ),
                userId
        );

        return Long.valueOf(1).equals(result);
    }

    // 입장 완료 시 자리 반환, JWT 삭제 및 다음 입장 이벤트 발행
    public boolean complete(String userId) {

        String script = """
                -- 1. ADMITTED 상태인지 확인
                if redis.call('GET', KEYS[1]) ~= 'ADMITTED' then
                    return 0
                end

                -- 2. 전역 입장 인원 감소
                redis.call('DECR', KEYS[2])

                -- 3. JWT 삭제
                redis.call('DEL', KEYS[3])

                -- 4. 완료 상태로 변경 (1시간 유지)
                redis.call('SET', KEYS[1], 'COMPLETED', 'EX', 3600)

                -- 5. 기존 대기번호 삭제
                redis.call('DEL', KEYS[5])

                -- 6. 다음 대기자 입장 처리 이벤트 발행
                redis.call('XADD', KEYS[4], '*', 'type', 'ADMISSION_REQUESTED')

                return 1
                """;

        Long result = redisTemplate.execute(
                new DefaultRedisScript<>(script, Long.class),
                List.of(
                        "waiting:state:" + userId,
                        ADMITTED_COUNT,
                        "waiting:jwt:" + userId,
                        WAITING_EVENTS,
                        "waiting:score:" + userId
                )
        );

        return Long.valueOf(1).equals(result);
    }

    // 현재 입장 인원 조회
    public int getAdmittedCount() {
        String value = redisTemplate.opsForValue().get(ADMITTED_COUNT);
        return value == null ? 0 : Integer.parseInt(value);
    }

    // 최대 100명 중 남은 자리 조회
    public int getAvailableCapacity() {
        return Math.max(0, 100 - getAdmittedCount());
    }
}
