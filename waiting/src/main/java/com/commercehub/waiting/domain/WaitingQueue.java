package com.commercehub.waiting.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "waiting_queue")
@Getter
@NoArgsConstructor
public class WaitingQueue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WaitingStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime enteredAt;

    public WaitingQueue(Long userId) {
        this.userId = userId;
        this.status = WaitingStatus.WAITING;
        this.createdAt = LocalDateTime.now();
    }

    public void enter() {
        this.status = WaitingStatus.ENTERED;
        this.enteredAt = LocalDateTime.now();
    }
}
