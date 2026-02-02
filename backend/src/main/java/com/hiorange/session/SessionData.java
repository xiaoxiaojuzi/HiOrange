package com.hiorange.session;

import com.hiorange.events.Event;

import java.util.ArrayList;
import java.util.List;

/**
 * In-memory session data per anonymous user (keyed by session_id cookie).
 */
public class SessionData {
    private String defaultAddress;
    private final List<Event> events = new ArrayList<>();

    public String getDefaultAddress() {
        return defaultAddress;
    }

    public void setDefaultAddress(String defaultAddress) {
        this.defaultAddress = defaultAddress;
    }

    public List<Event> getEvents() {
        return events;
    }
}
