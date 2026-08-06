package com.orchestrate.api;

public record ScheduleRequest(
    String caseId,
    String roomId,
    int startMinute
) {}
