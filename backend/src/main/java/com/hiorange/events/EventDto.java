package com.hiorange.events;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request/response body for feeding/care event. Type-specific fields per design 2.6.1.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record EventDto(
        String id,
        String type,
        String startTime,
        String endTime,
        Integer durationLeft,
        Integer durationRight,
        Integer amount,
        String changeTime,
        String status,
        Boolean redBottom,
        String poopColor,
        String poopShape
) {
    public static EventDto fromEvent(Event e) {
        return new EventDto(
                e.getId(),
                e.getType(),
                e.getStartTime(),
                e.getEndTime(),
                e.getDurationLeft(),
                e.getDurationRight(),
                e.getAmount(),
                e.getChangeTime(),
                e.getStatus(),
                e.getRedBottom(),
                e.getPoopColor(),
                e.getPoopShape()
        );
    }

    public void applyToEvent(Event e) {
        if (type != null) e.setType(type);
        if (startTime != null) e.setStartTime(startTime);
        if (endTime != null) e.setEndTime(endTime);
        if (durationLeft != null) e.setDurationLeft(durationLeft);
        if (durationRight != null) e.setDurationRight(durationRight);
        if (amount != null) e.setAmount(amount);
        if (changeTime != null) e.setChangeTime(changeTime);
        if (status != null) e.setStatus(status);
        if (redBottom != null) e.setRedBottom(redBottom);
        if (poopColor != null) e.setPoopColor(poopColor);
        if (poopShape != null) e.setPoopShape(poopShape);
    }
}
