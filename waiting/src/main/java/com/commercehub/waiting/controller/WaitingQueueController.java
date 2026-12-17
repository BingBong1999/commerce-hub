
package com.commercehub.waiting.controller;

import com.commercehub.waiting.dto.ResponseDTO;
import com.commercehub.waiting.repository.WaitingRedisRepository;
import com.commercehub.waiting.service.AdmissionJwtRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/waiting")
@Log4j2
public class WaitingQueueController {

    private final WaitingRedisRepository waitingRedisRepository;
    private final AdmissionJwtRegistry admissionJwtRegistry;

    @PostMapping("/register")
    public ResponseDTO register(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        boolean registered = waitingRedisRepository.register(userId);

        if (!registered) {
            return new ResponseDTO(false, "이미 대기 또는 입장 중인 사용자입니다.");
        }

        return new ResponseDTO(false, "대기열에 등록되었습니다.");
    }

    @GetMapping("/status")
    public Map<String, Object> status(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        String state = waitingRedisRepository.getState(userId);
        log.info("{}의 state={}", userId, state);

        String token = admissionJwtRegistry.get(userId);
        log.info("{}의 token={}", userId, token);

        boolean admitted = token != null;
        Long waitingRank = admitted ? null : waitingRedisRepository.getWaitingRank(userId);
        log.info("{}의 token={}", userId, token);

        Map<String, Object> response = new HashMap<>();
        response.put("admitted", admitted);
        response.put("message", getStatusMessage(admitted, waitingRank, state));
        response.put("admissionToken", admitted ? token : "");

        if ( waitingRank != null ) {
            response.put("waitingRank", "대기번호: " + waitingRank + "번");
        }

        return response;
    }

    private String getStatusMessage(boolean admitted, Long waitingRank, String state) {
        if (admitted) {
            return "입장 가능합니다.";
        }
        if (waitingRank != null) {
            return "대기 중입니다.";
        }
        if ("WAITING".equals(state) || "ISSUING".equals(state)) {
            return "곧 입장합니다. 잠시 대기해주세요.";
        }
        if ("FAILED".equals(state)) {
            return "입장 처리에 실패했습니다. 대기열에 다시 등록해주세요.";
        }
        return "대기 중이 아닙니다. 대기열에 등록해주세요.";
    }

    @PostMapping("/complete")
    public ResponseDTO complete(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        if (!waitingRedisRepository.complete(userId)) {
            return new ResponseDTO(false, "입장 중인 사용자가 아닙니다.");
        }

        return new ResponseDTO(false, "작업이 완료되었습니다.");
    }

    @GetMapping("/capacity")
    public String capacity() {
        return "남은 자리: " + waitingRedisRepository.getAvailableCapacity();
    }
}
