package com.hiorange.events;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Response DTO for breastfeeding record. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record BreastfeedingDto(
        String id,
        String startTime,
        String endTime,
        Integer durationLeft,
        Integer durationRight
) {
    public static BreastfeedingDto fromEvent(Event e) {
        return e == null ? null : new BreastfeedingDto(
                e.getId(),
                e.getStartTime(),
                e.getEndTime(),
                e.getDurationLeft(),
                e.getDurationRight()
        );
    }

    public static BreastfeedingDto fromEventDto(EventDto dto) {
        return dto == null ? null : new BreastfeedingDto(
                dto.id(),
                dto.startTime(),
                dto.endTime(),
                dto.durationLeft(),
                dto.durationRight()
        );
    }

    /** PATCH body: all fields optional. */
    public void applyToEvent(Event e) {
        if (startTime != null) e.setStartTime(startTime);
        if (endTime != null) e.setEndTime(endTime);
        if (durationLeft != null) e.setDurationLeft(durationLeft);
        if (durationRight != null) e.setDurationRight(durationRight);
    }
}
