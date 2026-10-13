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

        WaitingQueue queue = repository.findByUserId(userId)
                .map(existing -> {
                    if (existing.getStatus() == WaitingStatus.COMPLETED) {
                        existing.requeue();
                    }
                    return existing;
                })
                .orElseGet(() ->
                        repository.save(new WaitingQueue(userId)));

        return getStatus(userId);
    }

    public WaitingQueue findByUserId(Long userId) {
        return waitingQueueRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("대기 정보 없음"));
    }

    public WaitingStatusResponse getStatus(Long userId) {

        WaitingQueue queue = repository.findByUserId(userId)
                .orElseThrow();

        long waitingNumber = 0;

        if (queue.getStatus() == WaitingStatus.WAITING) {
            waitingNumber =
                    repository.countByStatusAndIdLessThan(
                            WaitingStatus.WAITING,
                            queue.getId()
                    ) + 1;
        }

        return new WaitingStatusResponse(
                queue.getUserId(),
                queue.getStatus(),
                waitingNumber
        );
    }

    @Transactional
    public void complete(Long userId) {

        WaitingQueue queue = repository.findByUserId(userId)
                .orElseThrow();

        queue.complete();
    }
}
}