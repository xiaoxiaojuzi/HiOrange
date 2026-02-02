package com.hiorange.events;

import java.util.Objects;

/**
 * Feeding/care event per session. Type-specific fields: breastfeeding (startTime, endTime, durationLeft, durationRight),
 * formula (startTime, endTime, amount), diaper (changeTime, status, redBottom, poopColor?, poopShape?),
 * sleep (startTime, endTime).
 */
public class Event {
    private String id;
    private String sessionId;
    private String type;
    private String startTime;
    private String endTime;
    private Integer durationLeft;
    private Integer durationRight;
    private Integer amount;
    private String changeTime;
    private String status; // poop, pee, both
    private Boolean redBottom;
    private String poopColor;
    private String poopShape;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public Integer getDurationLeft() { return durationLeft; }
    public void setDurationLeft(Integer durationLeft) { this.durationLeft = durationLeft; }
    public Integer getDurationRight() { return durationRight; }
    public void setDurationRight(Integer durationRight) { this.durationRight = durationRight; }
    public Integer getAmount() { return amount; }
    public void setAmount(Integer amount) { this.amount = amount; }
    public String getChangeTime() { return changeTime; }
    public void setChangeTime(String changeTime) { this.changeTime = changeTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Boolean getRedBottom() { return redBottom; }
    public void setRedBottom(Boolean redBottom) { this.redBottom = redBottom; }
    public String getPoopColor() { return poopColor; }
    public void setPoopColor(String poopColor) { this.poopColor = poopColor; }
    public String getPoopShape() { return poopShape; }
    public void setPoopShape(String poopShape) { this.poopShape = poopShape; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Event event = (Event) o;
        return Objects.equals(id, event.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
