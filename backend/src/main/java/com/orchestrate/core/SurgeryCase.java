package com.orchestrate.core;

public record SurgeryCase(
    String id,
    String procedure,
    Priority priority,
    String surgeon,
    int durationMinutes,
    String requiredCapability,
    int nursesRequired,
    boolean anesthesiaRequired
) {}
