package com.hiorange.events;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Response DTO for formula record. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record FormulaDto(
        String id,
        String startTime,
        String endTime,
        Integer amount
) {
    public static FormulaDto fromEvent(Event e) {
        return e == null ? null : new FormulaDto(
                e.getId(),
                e.getStartTime(),
                e.getEndTime(),
                e.getAmount()
        );
    }

    public static FormulaDto fromEventDto(EventDto dto) {
        return dto == null ? null : new FormulaDto(
                dto.id(),
                dto.startTime(),
                dto.endTime(),
                dto.amount()
        );
    }

    /** PATCH body: all fields optional. */
    public void applyToEvent(Event e) {
        if (startTime != null) e.setStartTime(startTime);
        if (endTime != null) e.setEndTime(endTime);
        if (amount != null) e.setAmount(amount);
    }
}
