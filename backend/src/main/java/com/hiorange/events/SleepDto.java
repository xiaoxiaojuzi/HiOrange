package com.hiorange.events;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Response DTO for sleep record. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SleepDto(
        String id,
        String startTime,
        String endTime
) {
    public static SleepDto fromEvent(Event e) {
        return e == null ? null : new SleepDto(
                e.getId(),
                e.getStartTime(),
                e.getEndTime()
        );
    }

    public static SleepDto fromEventDto(EventDto dto) {
        return dto == null ? null : new SleepDto(
                dto.id(),
                dto.startTime(),
                dto.endTime()
        );
    }

    /** PATCH body: all fields optional. */
    public void applyToEvent(Event e) {
        if (startTime != null) e.setStartTime(startTime);
        if (endTime != null) e.setEndTime(endTime);
    }
}
