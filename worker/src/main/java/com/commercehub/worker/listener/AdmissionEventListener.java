package com.commercehub.worker.listener;

import com.commercehub.worker.service.AdmissionWorker;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdmissionEventListener {

    private final StringRedisTemplate redisTemplate;
    private final AdmissionWorker admissionWorker;

    private static final String STREAM = "waiting:events";
    private static final String GROUP = "admission-workers";
    private static final String CONSUMER = "worker-1";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private volatile boolean running = true;

    // Worker 실행 시 Consumer Group 생성 후 이벤트 수신 시작
    @PostConstruct
    public void start() {
        try {
            redisTemplate.opsForStream().createGroup(STREAM, ReadOffset.from("0"), GROUP);
        } catch (org.springframework.data.redis.RedisSystemException e) {
            // 이미 Consumer Group이 존재하면 그대로 사용
            if (!org.springframework.core.NestedExceptionUtils.getMostSpecificCause(e).getMessage().contains("BUSYGROUP")) {
                throw e;
            }
        }

        executor.submit(this::listen);
    }

    // Redis Stream 이벤트가 들어올 때까지 블로킹 대기
    private void listen() {

        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                List<MapRecord<String, Object, Object>> messages =
                        redisTemplate.opsForStream().read(
                                // 소비자 그룹과 소비자 지정
                                Consumer.from(GROUP, CONSUMER),
                                // 최대 1개의 메세지 조회, 메세지가 없으면 최대 5초 대기
                                StreamReadOptions.empty().count(1).block(Duration.ofSeconds(5)),
                                // Consumer 그룹에 아직 전달되지 않은 새로운 메세지 조회
                                StreamOffset.create(STREAM, ReadOffset.lastConsumed())
                        );

                if (messages == null || messages.isEmpty()) {
                    continue;
                }

                for (MapRecord<String, Object, Object> message : messages) {

                    // 등록 / 완료 이벤트
                    admissionWorker.processAvailable();

                    // 입장 처리 성공 후 이벤트 ACK
                    redisTemplate.opsForStream().acknowledge(STREAM, GROUP, message.getId());
                }

            } catch (Exception e) {

                e.printStackTrace();

                if (running) {
                    log.error("입장 이벤트 처리 실패", e);
                }
            }
        }
    }

    @PreDestroy
    public void stop() {
        running = false;
        executor.shutdownNow();
    }
}