package com.commercehub.waiting.controller;

import com.commercehub.waiting.dto.WaitingStatusResponse;
import com.commercehub.waiting.service.WaitingQueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/waiting")
public class WaitingQueueController {

    private final WaitingQueueService waitingQueueService;

    /* 큐에 사용자를 대기열에 등록한다. */
    @PostMapping("/register")
    public WaitingStatusResponse register(@RequestParam Long userId) {
        return waitingQueueService.register(userId);
    }

    /* 사용자의 상태값을 확인한다. */
    @GetMapping("/status")
    public WaitingStatusResponse status(@RequestParam Long userId) {
        return waitingQueueService.getStatus(userId);
    }

    /* 사용자의 상태값을 확인한다. */
    @GetMapping("/complete")
    public WaitingStatusResponse complete(@RequestParam Long userId) {
        return waitingQueueService.complete(userId);
    }
}