package com.commercehub.worker.service;

import com.commercehub.worker.repository.AdmissionRedisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdmissionWorker {

    private final AdmissionRedisRepository admissionRedisRepository;
    private final AdmissionJwtService admissionJwtService;

    // 빈자리가 있는 동안 대기자를 순서대로 입장 처리
    public void processAvailable() {

        while (true) {

            // 1. Worker → Redis: Lua Script 실행 요청
            // Redis가 입장 인원을 확인하고 userId 반환
            String userId = admissionRedisRepository.admit();

            // 2. 빈자리가 없거나 대기자가 없으면 종료
            if (userId == null) {
                return;
            }

            // 3. Worker 내부 AdmissionJwtService에서 JWT 발급
            String token = admissionJwtService.issue(userId);

            // 4. Worker → Redis: JWT 저장 및 ADMITTED 상태 변경
            boolean saved = admissionRedisRepository.saveAdmission(userId, token);

            if (!saved) {
                throw new IllegalStateException("입장 확정 실패: " + userId);
            }
        }
    }
}