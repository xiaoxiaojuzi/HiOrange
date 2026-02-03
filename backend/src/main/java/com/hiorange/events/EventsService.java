package com.hiorange.events;

import com.hiorange.session.SessionService;
import com.hiorange.session.SessionData;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class EventsService {

    private final SessionService sessionService;
    private final EventValidator eventValidator;

    public EventsService(SessionService sessionService, EventValidator eventValidator) {
        this.sessionService = sessionService;
        this.eventValidator = eventValidator;
    }

    public List<String> validate(EventDto dto) {
        return eventValidator.validate(dto);
    }

    public EventDto addEvent(String sessionId, EventDto dto) {
        SessionData session = sessionService.getOrCreate(sessionId);
        Event event = new Event();
        event.setId(UUID.randomUUID().toString());
        event.setSessionId(sessionId);
        copyDtoToEvent(dto, event);
        session.getEvents().add(event);
        return EventDto.fromEvent(event);
    }

    public List<EventDto> getEvents(String sessionId) {
        SessionData session = sessionService.getOrCreate(sessionId);
        return session.getEvents().stream().map(EventDto::fromEvent).collect(Collectors.toList());
    }

    public List<EventDto> getEventsByType(String sessionId, String type) {
        SessionData session = sessionService.getOrCreate(sessionId);
        return session.getEvents().stream()
                .filter(e -> type.equals(e.getType()))
                .map(EventDto::fromEvent)
                .collect(Collectors.toList());
    }

    /**
     * 外出建议用：每种类型（breastfeeding, formula, diaper, sleep）只取最新一条记录。
     * 「最新」仅按 startTime 比较（字符串比较）。
     */
    public List<EventDto> getLatestEventPerType(String sessionId) {
        List<String> types = List.of("breastfeeding", "formula", "diaper", "sleep");
        List<EventDto> result = new ArrayList<>();
        for (String type : types) {
            EventDto latest = getLatestEventByType(sessionId, type);
            if (latest != null) result.add(latest);
        }
        return result;
    }

    private static String latestTime(Event e) {
        String t = e.getStartTime();
        return t != null && !t.isEmpty() ? t : "";
    }

    private EventDto getLatestEventByType(String sessionId, String type) {
        SessionData session = sessionService.getOrCreate(sessionId);
        return session.getEvents().stream()
                .filter(e -> type.equals(e.getType()))
                .max(Comparator.comparing(EventsService::latestTime))
                .map(EventDto::fromEvent)
                .orElse(null);
    }

    public EventDto getEvent(String sessionId, String id) {
        Event event = findEvent(sessionId, id);
        return event != null ? EventDto.fromEvent(event) : null;
    }

    public EventDto getEventByType(String sessionId, String id, String type) {
        Event event = findEvent(sessionId, id);
        if (event == null || !type.equals(event.getType())) return null;
        return EventDto.fromEvent(event);
    }

    public boolean deleteEventByType(String sessionId, String id, String type) {
        Event event = findEvent(sessionId, id);
        if (event == null || !type.equals(event.getType())) return false;
        return sessionService.getOrCreate(sessionId).getEvents().removeIf(e -> e.getId().equals(id));
    }

    public EventDto updateEvent(String sessionId, String id, EventDto dto) {
        Event event = findEvent(sessionId, id);
        if (event == null) return null;
        if (dto != null) dto.applyToEvent(event);
        return EventDto.fromEvent(event);
    }

    public boolean deleteEvent(String sessionId, String id) {
        return sessionService.getOrCreate(sessionId).getEvents().removeIf(e -> e.getId().equals(id));
    }

    private Event findEvent(String sessionId, String id) {
        SessionData session = sessionService.getOrCreate(sessionId);
        return session.getEvents().stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    private void copyDtoToEvent(EventDto dto, Event event) {
        event.setType(dto.type());
        event.setStartTime(dto.startTime());
        event.setEndTime(dto.endTime());
        event.setDurationLeft(dto.durationLeft());
        event.setDurationRight(dto.durationRight());
        event.setAmount(dto.amount());
        event.setChangeTime(dto.changeTime());
        event.setStatus(dto.status());
        event.setRedBottom(dto.redBottom());
        event.setPoopColor(dto.poopColor());
        event.setPoopShape(dto.poopShape());
    }
}
