/*
package com.commercehub.waiting.repository;

import com.commercehub.waiting.domain.WaitingQueue;
import com.commercehub.waiting.domain.WaitingStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WaitingQueueRepository
        extends JpaRepository<WaitingQueue, Long> {

    Optional<WaitingQueue> findByUserId(Long userId);

    long countByStatus(WaitingStatus status);

    long countByStatusAndIdLessThan(
            WaitingStatus status,
            Long id
    );

    List<WaitingQueue> findByStatusOrderByIdAsc(
            WaitingStatus status,
            Pageable pageable
    );
}*/
