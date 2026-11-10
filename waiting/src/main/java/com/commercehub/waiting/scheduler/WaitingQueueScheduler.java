/*
package com.commercehub.waiting.scheduler;

import com.commercehub.waiting.domain.WaitingQueue;
import com.commercehub.waiting.domain.WaitingStatus;
import com.commercehub.waiting.repository.WaitingQueueRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
//@Component
@RequiredArgsConstructor
public class WaitingQueueScheduler {

    private static final int MAX_CAPACITY = 100;

    private final WaitingQueueRepository repository;

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void enterUsers() {

        long acceptedCount = repository.countByStatus(WaitingStatus.ACCEPTED);

        log.info("현재 입장 인원={}", acceptedCount);

        if (acceptedCount > 100) {
            log.error("입장 정원 초과! 현재 인원={}", acceptedCount);
        }

        long enteredCount = repository.countByStatus(WaitingStatus.ACCEPTED);

        int available = MAX_CAPACITY - (int) enteredCount;

        if (available <= 0) {
            return;
        }

        List<WaitingQueue> users = repository.findByStatusOrderByIdAsc(
                WaitingStatus.WAITING,
                PageRequest.of(0, available)
        );

        users.forEach(WaitingQueue::accepted);
    }
}*/
