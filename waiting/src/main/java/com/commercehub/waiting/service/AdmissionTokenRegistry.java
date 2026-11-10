package com.commercehub.waiting.service;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AdmissionTokenRegistry {

    private final Map<String, String> tokens = new ConcurrentHashMap<>();

    public void save(String userId, String token) {
        tokens.put(userId, token);
    }

    public String get(String userId) {
        return tokens.get(userId);
    }

    public boolean remove(String userId) {
        return tokens.remove(userId) != null;
    }
}