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
@RequestMapping("/api/diapers")
public class DiaperController {

    private static final String TYPE = EventValidator.TYPE_DIAPER;
    private final EventsService eventsService;
    private final EventValidator eventValidator;

    public DiaperController(EventsService eventsService, EventValidator eventValidator) {
        this.eventsService = eventsService;
        this.eventValidator = eventValidator;
    }

    @GetMapping
    public ResponseEntity<PaginatedListResponse<DiaperDto>> list(HttpServletRequest request) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) return ResponseEntity.badRequest().build();
        List<DiaperDto> items = eventsService.getEventsByType(sessionId, TYPE).stream()
                .map(DiaperDto::fromEventDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(PaginatedListResponse.singlePage(items));
    }

    @PostMapping
    public ResponseEntity<?> create(HttpServletRequest request, @RequestBody DiaperRequest body) {
        String sessionId = (String) request.getAttribute(SessionFilter.REQUEST_ATTR_SESSION_ID);
        if (sessionId == null) return ResponseEntity.badRequest().build();
        EventDto dto = new EventDto(null, TYPE, null, null, null, null, null,
                body.changeTime(), body.status(), body.redBottom(), body.poopColor(), body.poopShape());
        List<String> errors = eventValidator.validate(dto);
        if (!errors.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(ApiErrorResponse.validationFromMessages(request.getRequestURI(), errors));
        }
        EventDto created = eventsService.addEvent(sessionId, dto);
        var location = fromCurrentContextPath().path("/api/diapers/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(DiaperDto.fromEventDto(created));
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
