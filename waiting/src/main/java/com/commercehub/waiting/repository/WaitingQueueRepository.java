package com.commercehub.waiting.repository;

import com.commercehub.waiting.domain.WaitingQueue;
import com.commercehub.waiting.domain.WaitingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WaitingQueueRepository
        extends JpaRepository<WaitingQueue, Long> {

    Optional<WaitingQueue> findByUserId(Long userId);

    List<WaitingQueue> findTop10ByStatusOrderByCreatedAtAsc(
            WaitingStatus status
    );
}