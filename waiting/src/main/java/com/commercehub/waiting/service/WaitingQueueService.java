package com.commercehub.waiting.service;

import com.commercehub.waiting.domain.WaitingQueue;
import com.commercehub.waiting.repository.WaitingQueueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WaitingQueueService {

    private final WaitingQueueRepository waitingQueueRepository;

    public WaitingQueue register(Long userId) {

        return waitingQueueRepository.findByUserId(userId)
                .orElseGet(() ->
                        waitingQueueRepository.save(
                                new WaitingQueue(userId)
                        )
                );
    }

    public WaitingQueue findByUserId(Long userId) {
        return waitingQueueRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("대기 정보 없음"));
    }
}