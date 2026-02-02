package com.hiorange.events;

import com.hiorange.session.SessionFilter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/diaper")
public class DiaperController {

    private static final String TYPE = EventValidator.TYPE_DIAPER;
    private final EventsService eventsService;
    private final EventValidator eventValidator;

    public DiaperController(EventsService eventsService, EventValidator eventValidator) {
        this.eventsService = eventsService;
        this.eventValidator = eventValidator;
    }

    @GetMapping
    public ResponseEntity<DiaperListResponse> list(HttpServletRequest request) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) return ResponseEntity.badRequest().build();
        List<DiaperDto> events = eventsService.getEventsByType(sessionId, TYPE).stream()
                .map(DiaperDto::fromEventDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(new DiaperListResponse(events));
    }

    @PostMapping
    public ResponseEntity<?> create(HttpServletRequest request, @RequestBody DiaperRequest body) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) return ResponseEntity.badRequest().build();
        EventDto dto = new EventDto(null, TYPE, null, null, null, null, null,
                body.changeTime(), body.status(), body.redBottom(), body.poopColor(), body.poopShape());
        List<String> errors = eventValidator.validate(dto);
        if (!errors.isEmpty()) return ResponseEntity.badRequest().body(new ValidationErrorResponse(errors));
        EventDto created = eventsService.addEvent(sessionId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(DiaperDto.fromEventDto(created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DiaperDto> get(HttpServletRequest request, @PathVariable String id) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) return ResponseEntity.badRequest().build();
        EventDto event = eventsService.getEventByType(sessionId, id, TYPE);
        if (event == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(DiaperDto.fromEventDto(event));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> update(HttpServletRequest request, @PathVariable String id, @RequestBody DiaperDto body) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) return ResponseEntity.badRequest().build();
        if (eventsService.getEventByType(sessionId, id, TYPE) == null) return ResponseEntity.notFound().build();
        EventDto patchDto = new EventDto(null, null, null, null, null, null, null,
                body != null ? body.changeTime() : null, body != null ? body.status() : null, body != null ? body.redBottom() : null,
                body != null ? body.poopColor() : null, body != null ? body.poopShape() : null);
        EventDto updated = eventsService.updateEvent(sessionId, id, patchDto);
        return ResponseEntity.ok(DiaperDto.fromEventDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(HttpServletRequest request, @PathVariable String id) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) return ResponseEntity.badRequest().build();
        if (!eventsService.deleteEventByType(sessionId, id, TYPE)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
