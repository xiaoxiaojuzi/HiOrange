package com.hiorange.events;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Response DTO for diaper record. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DiaperDto(
        String id,
        String changeTime,
        String status,
        Boolean redBottom,
        String poopColor,
        String poopShape
) {
    public static DiaperDto fromEvent(Event e) {
        return e == null ? null : new DiaperDto(
                e.getId(),
                e.getChangeTime(),
                e.getStatus(),
                e.getRedBottom(),
                e.getPoopColor(),
                e.getPoopShape()
        );
    }

    public static DiaperDto fromEventDto(EventDto dto) {
        return dto == null ? null : new DiaperDto(
                dto.id(),
                dto.changeTime(),
                dto.status(),
                dto.redBottom(),
                dto.poopColor(),
                dto.poopShape()
        );
    }

    /** PATCH body: all fields optional. */
    public void applyToEvent(Event e) {
        if (changeTime != null) e.setChangeTime(changeTime);
        if (status != null) e.setStatus(status);
        if (redBottom != null) e.setRedBottom(redBottom);
        if (poopColor != null) e.setPoopColor(poopColor);
        if (poopShape != null) e.setPoopShape(poopShape);
    }
}
