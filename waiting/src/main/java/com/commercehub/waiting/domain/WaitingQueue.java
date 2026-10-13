package com.commercehub.waiting.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

package com.commercehub.waiting.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "waiting_queue")
public class WaitingQueue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WaitingStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime enteredAt;
    private LocalDateTime completedAt;

    public WaitingQueue(Long userId) {
        this.userId = userId;
        this.status = WaitingStatus.WAITING;
        this.createdAt = LocalDateTime.now();
    }

    public void enter() {
        this.status = WaitingStatus.ENTERED;
        this.enteredAt = LocalDateTime.now();
    }

    public void complete() {
        this.status = WaitingStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }

    public void requeue() {
        this.status = WaitingStatus.WAITING;
        this.createdAt = LocalDateTime.now();
        this.enteredAt = null;
        this.completedAt = null;
    }
}
