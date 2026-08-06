package com.orchestrate.core;

public record Assignment(
    String caseId,
    String roomId,
    int startMinute,
    int endMinute
) {
    public boolean overlaps(int otherStart, int otherEnd) {
        return startMinute < otherEnd && otherStart < endMinute;
    }
}
