package com.commercehub.worker.service;

import com.commercehub.worker.repository.AdmissionRedisRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
@Log4j2
public class AdmissionWorker {

    private final AdmissionRedisRepository admissionRedisRepository;
    private final AdmissionJwtService admissionJwtService;
    private final AtomicInteger failureCount = new AtomicInteger(0);

    // 빈자리가 있는 동안 대기자를 순서대로 입장 처리
    public void processAvailable() {

        while (true) {

            // Redis가 입장 인원을 확인하고 userId 반환
            String userId = admissionRedisRepository.admit();

            if (failureCount.getAndIncrement() == 0) {
                throw new RuntimeException("Worker 장애 테스트");
            }

            // 2. 빈자리가 없거나 대기자가 없으면 종료
            if (userId == null) {
                return;
            }

            // 3. Worker 내부 AdmissionJwtService에서 JWT 발급
            String token = admissionJwtService.issue(userId);
            log.info("userId: {} 의 토큰 발급 완료", userId);

            // 4. Worker → Redis: JWT 저장 및 ADMITTED 상태 변경
            boolean saved = admissionRedisRepository.saveAdmission(userId, token);
            log.info("userId: {} 의 토큰 저장 완료", userId);
            if (!saved) {
                throw new IllegalStateException("입장 확정 실패: " + userId);
            }
        }
    }
}