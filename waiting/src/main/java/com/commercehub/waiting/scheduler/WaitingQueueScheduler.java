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

    private final WaitingQueueRepository waitingQueueRepository;

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void enterUsers() {

        List<WaitingQueue> waitingUsers =
                waitingQueueRepository
                        .findTop10ByStatusOrderByCreatedAtAsc(
                                WaitingStatus.WAITING
                        );

        for (WaitingQueue waiting : waitingUsers) {
            waiting.enter();
        }
    }
}