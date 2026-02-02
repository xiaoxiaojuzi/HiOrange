package com.hiorange.events;

import com.hiorange.session.SessionFilter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/breastfeeding")
public class BreastfeedingController {

    private static final String TYPE = EventValidator.TYPE_BREASTFEEDING;
    private final EventsService eventsService;
    private final EventValidator eventValidator;

    public BreastfeedingController(EventsService eventsService, EventValidator eventValidator) {
        this.eventsService = eventsService;
        this.eventValidator = eventValidator;
    }

    @GetMapping
    public ResponseEntity<BreastfeedingListResponse> list(HttpServletRequest request) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) return ResponseEntity.badRequest().build();
        List<BreastfeedingDto> events = eventsService.getEventsByType(sessionId, TYPE).stream()
                .map(BreastfeedingDto::fromEventDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(new BreastfeedingListResponse(events));
    }

    @PostMapping
    public ResponseEntity<?> create(HttpServletRequest request, @RequestBody BreastfeedingRequest body) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) return ResponseEntity.badRequest().build();
        EventDto dto = new EventDto(null, TYPE, body.startTime(), body.endTime(), body.durationLeft(), body.durationRight(),
                null, null, null, null, null, null);
        List<String> errors = eventValidator.validate(dto);
        if (!errors.isEmpty()) return ResponseEntity.badRequest().body(new ValidationErrorResponse(errors));
        EventDto created = eventsService.addEvent(sessionId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(BreastfeedingDto.fromEventDto(created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BreastfeedingDto> get(HttpServletRequest request, @PathVariable String id) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) return ResponseEntity.badRequest().build();
        EventDto event = eventsService.getEventByType(sessionId, id, TYPE);
        if (event == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(BreastfeedingDto.fromEventDto(event));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> update(HttpServletRequest request, @PathVariable String id, @RequestBody BreastfeedingDto body) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) return ResponseEntity.badRequest().build();
        EventDto existing = eventsService.getEventByType(sessionId, id, TYPE);
        if (existing == null) return ResponseEntity.notFound().build();
        EventDto patchDto = new EventDto(null, null, body != null ? body.startTime() : null, body != null ? body.endTime() : null,
                body != null ? body.durationLeft() : null, body != null ? body.durationRight() : null, null, null, null, null, null, null);
        EventDto updated = eventsService.updateEvent(sessionId, id, patchDto);
        return ResponseEntity.ok(BreastfeedingDto.fromEventDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(HttpServletRequest request, @PathVariable String id) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) return ResponseEntity.badRequest().build();
        if (!eventsService.deleteEventByType(sessionId, id, TYPE)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
