package com.commercehub.waiting.scheduler;

import com.commercehub.waiting.domain.WaitingQueue;
import com.commercehub.waiting.domain.WaitingStatus;
import com.commercehub.waiting.repository.WaitingQueueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class WaitingQueueScheduler {

    /*
    *
    * Scheduler
    → 일정 주기로 DB 조회
    → ENTERED 개수 조회
    → 남은 자리 계산
    → WAITING 앞번호 조회
    → ENTERED UPDATE
    *
    * */

    private static final int MAX_CAPACITY = 100;

    private final WaitingQueueRepository waitingQueueRepository;

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void enterUsers() {

        long enteredCount =
                repository.countByStatus(WaitingStatus.ENTERED);

        int available =
                MAX_CAPACITY - (int) enteredCount;

        if (available <= 0) {
            return;
        }

        List<WaitingQueue> users =
                repository.findByStatusOrderByIdAsc(
                        WaitingStatus.WAITING,
                        PageRequest.of(0, available)
                );

        users.forEach(WaitingQueue::enter);
    }
}