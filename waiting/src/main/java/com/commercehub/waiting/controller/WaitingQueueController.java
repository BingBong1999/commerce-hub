package com.commercehub.waiting.controller;

import com.commercehub.waiting.dto.MQResponse;
import com.commercehub.waiting.producer.WaitingQueueProducer;
import com.commercehub.waiting.service.AdmissionCapacityManager;
import com.commercehub.waiting.session.SessionRegistry;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/waiting")
public class WaitingQueueController {

//    private final WaitingQueueService waitingQueueService;


//    /* 큐에 사용자를 대기열에 등록한다. */
//    @PostMapping("/register")
//    public WaitingStatusResponse register(@RequestParam Long userId) {
//        return waitingQueueService.register(userId);
//    }
//
//    /* 사용자의 상태값을 확인한다. */
//    @GetMapping("/status")
//    public WaitingStatusResponse status(@RequestParam Long userId) {
//        return waitingQueueService.getStatus(userId);
//    }
//
//    /* 사용자의 상태값을 확인한다. */
//    @GetMapping("/complete")
//    public WaitingStatusResponse complete(@RequestParam Long userId) {
//        return waitingQueueService.complete(userId);
//    }

    private final WaitingQueueProducer producer;
    private final SessionRegistry sessionRegistry;
    private final AdmissionCapacityManager capacityManager;

    @PostMapping("/register")
    public MQResponse register(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        session.setAttribute("waiting", true);
        session.setAttribute("admitted", false);

        sessionRegistry.add(session);
        producer.send(session.getId());

        return new MQResponse(false, "대기열에 등록되었습니다.");
    }

    @GetMapping("/status")
    public MQResponse status(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        boolean admitted = Boolean.TRUE.equals(session.getAttribute("admitted"));

        return new MQResponse(admitted, admitted ? "입장 가능합니다." : "대기 중입니다.");
    }

    @PostMapping("/complete")
    public MQResponse complete(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        session.setAttribute("admitted", false);
        session.setAttribute("waiting", false);

        sessionRegistry.remove(session.getId());
        capacityManager.release();

        return new MQResponse(false,"작업이 완료되었습니다.");
    }

    @GetMapping("/capacity")
    public String capacity() {

        return " 남은 자리: "
                + capacityManager.getAvailableCapacity();
    }
}