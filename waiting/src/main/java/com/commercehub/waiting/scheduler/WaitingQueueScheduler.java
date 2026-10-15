package com.commercehub.waiting.scheduler;

import com.commercehub.waiting.domain.WaitingQueue;
import com.commercehub.waiting.domain.WaitingStatus;
import com.commercehub.waiting.repository.WaitingQueueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class WaitingQueueScheduler {

    private static final int MAX_CAPACITY = 100;

    private final WaitingQueueRepository repository;

//    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void enterUsers() {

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
}