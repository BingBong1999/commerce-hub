package com.commercehub.worker.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.PendingMessage;
import org.springframework.data.redis.connection.stream.PendingMessages;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PendingEventRecoveryScheduler {

    private final StringRedisTemplate redisTemplate;
    private final AdmissionWorker admissionWorker;

    private static final String STREAM = "waiting:events";
    private static final String GROUP = "admission-workers";
    private static final String CONSUMER = "worker-1";

    @Scheduled(fixedDelay = 10000)
    public void recover() {

        // 1. ACK되지 않은 이벤트 최대 10개 조회
        PendingMessages pending = redisTemplate.opsForStream()
                .pending("waiting:events", "admission-workers", Range.unbounded(), 10);

        for (PendingMessage message : pending) {

            // 2. 1분 이상 처리되지 않은 이벤트만 회수
            List<MapRecord<String, Object, Object>> claimed =
                    redisTemplate.opsForStream().claim(
                            STREAM,
                            GROUP,
                            CONSUMER,
                            Duration.ofMinutes(1),
                            message.getId()
                    );

            for (MapRecord<String, Object, Object> record : claimed) {

                // 3. 현재 대기열 기준으로 입장 처리 재시도
                admissionWorker.processAvailable();

                // 4. 정상 처리 후 기존 이벤트 ACK
                redisTemplate.opsForStream()
                        .acknowledge("waiting:events", "admission-workers", record.getId());
            }
        }
    }
}