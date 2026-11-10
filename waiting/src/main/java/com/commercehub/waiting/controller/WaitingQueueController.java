package com.commercehub.waiting.controller;

import com.commercehub.waiting.dto.MQResponse;
import com.commercehub.waiting.producer.WaitingQueueProducer;
import com.commercehub.waiting.service.AdmissionCapacityManager;
import com.commercehub.waiting.service.AdmissionTokenRegistry;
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

    /* DB Queue 방식 */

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

    /* Session MQ 방식 */

//    private final WaitingQueueProducer producer;
//    private final SessionRegistry sessionRegistry;
//    private final AdmissionCapacityManager capacityManager;
//
//    @PostMapping("/register")
//    public MQResponse register(HttpServletRequest request) {
//
//        HttpSession session = request.getSession(true);
//
//        session.setAttribute("waiting", true);
//        session.setAttribute("admitted", false);
//
//        sessionRegistry.add(session);
//        producer.send(session.getId());
//
//        return new MQResponse(false, "대기열에 등록되었습니다.");
//    }
//
//    @GetMapping("/status")
//    public MQResponse status(HttpServletRequest request) {
//
//        HttpSession session = request.getSession(false);
//
//        boolean admitted = Boolean.TRUE.equals(session.getAttribute("admitted"));
//
//        return new MQResponse(admitted, admitted ? "입장 가능합니다." : "대기 중입니다.");
//    }
//
//    @PostMapping("/complete")
//    public MQResponse complete(HttpServletRequest request) {
//
//        HttpSession session = request.getSession(false);
//
//        session.setAttribute("admitted", false);
//        session.setAttribute("waiting", false);
//
//        sessionRegistry.remove(session.getId());
//        capacityManager.release();
//
//        return new MQResponse(false,"작업이 완료되었습니다.");
//    }
//
//    @GetMapping("/capacity")
//    public String capacity() {
//
//        return " 남은 자리: "
//                + capacityManager.getAvailableCapacity();
//    }


    private final WaitingQueueProducer producer;
    private final AdmissionCapacityManager capacityManager;
    private final AdmissionTokenRegistry admissionTokenRegistry;

    @PostMapping("/register")
    public MQResponse register(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        producer.send(userId);

        return new MQResponse(false, "대기열에 등록되었습니다.");
    }

    @GetMapping("/status")
    public Map<String, Object> status(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        String admissionToken = admissionTokenRegistry.get(userId);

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

        if (!admissionTokenRegistry.remove(userId)) {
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