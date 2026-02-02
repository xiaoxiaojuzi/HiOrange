package com.hiorange.session;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionService {

    private final Map<String, SessionData> store = new ConcurrentHashMap<>();

    public SessionData getOrCreate(String sessionId) {
        return store.computeIfAbsent(sessionId, k -> new SessionData());
    }

    public boolean hasSession(String sessionId) {
        return store.containsKey(sessionId);
    }
}
