package com.hiorange.events;

import com.hiorange.controller.ApiErrorResponse;
import com.hiorange.session.SessionFilter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentContextPath;

@RestController
@RequestMapping("/api/sleeps")
public class SleepController {

    private static final String TYPE = EventValidator.TYPE_SLEEP;
    private final EventsService eventsService;
    private final EventValidator eventValidator;

    public SleepController(EventsService eventsService, EventValidator eventValidator) {
        this.eventsService = eventsService;
        this.eventValidator = eventValidator;
    }

    @GetMapping
    public ResponseEntity<PaginatedListResponse<SleepDto>> list(HttpServletRequest request) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) return ResponseEntity.badRequest().build();
        List<SleepDto> items = eventsService.getEventsByType(sessionId, TYPE).stream()
                .map(SleepDto::fromEventDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(PaginatedListResponse.singlePage(items));
    }

    @PostMapping
    public ResponseEntity<?> create(HttpServletRequest request, @RequestBody SleepRequest body) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) return ResponseEntity.badRequest().build();
        EventDto dto = new EventDto(null, TYPE, body.startTime(), body.endTime(), null, null, null,
                null, null, null, null, null);
        List<String> errors = eventValidator.validate(dto);
        if (!errors.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(ApiErrorResponse.validationFromMessages(request.getRequestURI(), errors));
        }
        EventDto created = eventsService.addEvent(sessionId, dto);
        var location = fromCurrentContextPath().path("/api/sleeps/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(SleepDto.fromEventDto(created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SleepDto> get(HttpServletRequest request, @PathVariable String id) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) return ResponseEntity.badRequest().build();
        EventDto event = eventsService.getEventByType(sessionId, id, TYPE);
        if (event == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(SleepDto.fromEventDto(event));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> update(HttpServletRequest request, @PathVariable String id, @RequestBody SleepDto body) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) return ResponseEntity.badRequest().build();
        if (eventsService.getEventByType(sessionId, id, TYPE) == null) return ResponseEntity.notFound().build();
        EventDto patchDto = new EventDto(null, null, body != null ? body.startTime() : null, body != null ? body.endTime() : null,
                null, null, null, null, null, null, null, null);
        EventDto updated = eventsService.updateEvent(sessionId, id, patchDto);
        return ResponseEntity.ok(SleepDto.fromEventDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(HttpServletRequest request, @PathVariable String id) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) return ResponseEntity.badRequest().build();
        if (!eventsService.deleteEventByType(sessionId, id, TYPE)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
