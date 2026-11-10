package com.commercehub.waiting.controller;

import com.commercehub.waiting.dto.MQResponse;
import com.commercehub.waiting.producer.WaitingQueueProducer;
import com.commercehub.waiting.service.AdmissionCapacityManager;
import com.commercehub.waiting.service.AdmissionJwtRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/waiting")
public class WaitingQueueController {

    private final WaitingQueueProducer producer;
    private final AdmissionCapacityManager capacityManager;
    private final AdmissionJwtRegistry admissionJwtRegistry;

    @PostMapping("/register")
    public MQResponse register(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        producer.send(userId);

        return new MQResponse(false, "대기열에 등록되었습니다.");
    }

    @GetMapping("/status")
    public Map<String, Object> status(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        String admissionToken = admissionJwtRegistry.get(userId);

        boolean admitted = admissionToken != null;

        return Map.of(
                "admitted", admitted,
                "message", admitted ? "입장 가능합니다." : "대기 중입니다.",
                "admissionToken", admitted ? admissionToken : ""
        );
    }

    @PostMapping("/complete")
    public MQResponse complete(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        if (!admissionJwtRegistry.remove(userId)) {
            return new MQResponse(false, "입장권이 없습니다.");
        }

        capacityManager.release();

        return new MQResponse(false, "작업이 완료되었습니다.");
    }

    @GetMapping("/capacity")
    public String capacity() {

        return " 남은 자리: "
                + capacityManager.getAvailableCapacity();
    }
}