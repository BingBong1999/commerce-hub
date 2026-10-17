package com.commercehub.waiting.service;

import org.springframework.stereotype.Component;
import java.util.concurrent.Semaphore;

@Component
public class AdmissionCapacityManager {

    private static final int MAX_CAPACITY = 100;

    private final Semaphore semaphore = new Semaphore(MAX_CAPACITY, true);

    public void acquire() throws InterruptedException {
        semaphore.acquire();
    }

    public void release() {
        semaphore.release();
    }

    public int getAvailableCapacity() {
        return semaphore.availablePermits();
    }
}