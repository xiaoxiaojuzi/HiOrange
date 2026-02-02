package com.hiorange.events;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates EventDto by type: required and conditional required (e.g. diaper with poop needs poopColor, poopShape).
 */
@Component
public class EventValidator {

    public static final String TYPE_BREASTFEEDING = "breastfeeding";
    public static final String TYPE_FORMULA = "formula";
    public static final String TYPE_DIAPER = "diaper";
    public static final String TYPE_SLEEP = "sleep";

    public List<String> validate(EventDto dto) {
        List<String> errors = new ArrayList<>();
        if (dto == null || dto.type() == null || dto.type().isBlank()) {
            errors.add("type is required");
            return errors;
        }
        switch (dto.type()) {
            case TYPE_BREASTFEEDING -> validateBreastfeeding(dto, errors);
            case TYPE_FORMULA -> validateFormula(dto, errors);
            case TYPE_DIAPER -> validateDiaper(dto, errors);
            case TYPE_SLEEP -> validateSleep(dto, errors);
            default -> errors.add("invalid type: " + dto.type());
        }
        return errors;
    }

    private void validateBreastfeeding(EventDto dto, List<String> errors) {
        if (dto.startTime() == null || dto.startTime().isBlank()) errors.add("startTime required for breastfeeding");
        if (dto.endTime() == null || dto.endTime().isBlank()) errors.add("endTime required for breastfeeding");
        if (dto.durationLeft() == null) errors.add("durationLeft required for breastfeeding");
        if (dto.durationRight() == null) errors.add("durationRight required for breastfeeding");
    }

    private void validateFormula(EventDto dto, List<String> errors) {
        if (dto.startTime() == null || dto.startTime().isBlank()) errors.add("startTime required for formula");
        if (dto.endTime() == null || dto.endTime().isBlank()) errors.add("endTime required for formula");
        if (dto.amount() == null) errors.add("amount required for formula");
    }

    private void validateDiaper(EventDto dto, List<String> errors) {
        if (dto.changeTime() == null || dto.changeTime().isBlank()) errors.add("changeTime required for diaper");
        if (dto.status() == null || dto.status().isBlank()) errors.add("status required for diaper");
        if (dto.redBottom() == null) errors.add("redBottom required for diaper");
        if ("poop".equals(dto.status()) || "both".equals(dto.status())) {
            if (dto.poopColor() == null || dto.poopColor().isBlank()) errors.add("poopColor required when status is poop or both");
            if (dto.poopShape() == null || dto.poopShape().isBlank()) errors.add("poopShape required when status is poop or both");
        }
    }

    private void validateSleep(EventDto dto, List<String> errors) {
        if (dto.startTime() == null || dto.startTime().isBlank()) errors.add("startTime required for sleep");
        if (dto.endTime() == null || dto.endTime().isBlank()) errors.add("endTime required for sleep");
    }
}
