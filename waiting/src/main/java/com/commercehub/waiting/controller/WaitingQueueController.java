package com.commercehub.waiting.controller;

import com.commercehub.waiting.domain.WaitingQueue;
import com.commercehub.waiting.service.WaitingQueueService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/waiting")
public class WaitingQueueController {

    private final WaitingQueueService waitingQueueService;

    @PostMapping
    public WaitingQueue register(@RequestParam Long userId) {
        return waitingQueueService.register(userId);
    }

    @PostMapping("/enter")
    public WaitingStatusResponse enter(@RequestParam Long userId) {
        return waitingQueueService.register(userId);
    }

    @GetMapping("/status")
    public WaitingQueue status(@RequestParam Long userId) {
        return waitingQueueService.findByUserId(userId);
    }

    @PostMapping("/admit")
    public String admit(HttpServletRequest request) {

        HttpSession session = request.getSession(true);

        session.setAttribute("admitted", true);

        return session.getId();
    }
}