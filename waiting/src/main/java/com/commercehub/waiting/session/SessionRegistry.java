/*
package com.commercehub.waiting.session;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionRegistry {

    private final Map<String, HttpSession> sessions =
            new ConcurrentHashMap<>();

    public void add(HttpSession session) {
        sessions.put(session.getId(), session);
    }

    public HttpSession get(String sessionId) {
        return sessions.get(sessionId);
    }

    public void remove(String sessionId) {
        sessions.remove(sessionId);
    }
}*/
