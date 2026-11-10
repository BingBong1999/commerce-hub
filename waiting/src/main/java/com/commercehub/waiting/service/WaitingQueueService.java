/*
package com.commercehub.waiting.service;

import com.commercehub.waiting.domain.WaitingQueue;
import com.commercehub.waiting.domain.WaitingStatus;
import com.commercehub.waiting.dto.WaitingStatusResponse;
import com.commercehub.waiting.repository.WaitingQueueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WaitingQueueService {

    private final WaitingQueueRepository repository;

    public WaitingStatusResponse register(Long userId) {

        WaitingQueue user = repository.findByUserId(userId).orElse(null);

        if ( user != null ) {
            repository.delete(user);
            repository.flush();
        }

        repository.save(new WaitingQueue(userId));

        return getStatus(userId);
    }

    public WaitingStatusResponse getStatus(Long userId) {

        WaitingQueue queue = repository.findByUserId(userId).orElse(null);

        long waitingNumber = 0;

        if ( queue == null ) {
            return null;
        }

        if (queue.getStatus() == WaitingStatus.WAITING) {
            waitingNumber = repository.countByStatusAndIdLessThan(
                    WaitingStatus.WAITING,
                    queue.getId()
            ) + 1;
        }

        return new WaitingStatusResponse(
                queue.getUserId(),
                queue.getStatus(),
                waitingNumber,
                "사용자 정보가 정상적으로 조회되었습니다."
        );
    }

    public WaitingStatusResponse complete(Long userId) {

        WaitingQueue queue = repository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("대기열에 해당 사용자 정보가 존재하지 않습니다."));

        queue.complete();
        repository.save(queue);

        return new WaitingStatusResponse(
                queue.getUserId(),
                queue.getStatus(),
                -1,
                queue.getUserId() + "님의 대기열 정보가 정상적으로 수정되었습니다."
        );
    }
}*/
