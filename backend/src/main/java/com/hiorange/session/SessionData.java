package com.hiorange.session;

import java.util.ArrayList;
import java.util.List;

/**
 * In-memory session data per anonymous user (keyed by session_id cookie).
 */
public class SessionData {
    private String defaultAddress;
    private final List<Object> events = new ArrayList<>();

    public String getDefaultAddress() {
        return defaultAddress;
    }

    public void setDefaultAddress(String defaultAddress) {
        this.defaultAddress = defaultAddress;
    }

    public List<Object> getEvents() {
        return events;
    }
}
