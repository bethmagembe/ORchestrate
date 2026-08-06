package com.orchestrate.core;

import java.util.Set;

public record OperatingRoom(
    String id,
    String name,
    Set<String> capabilities
) {}
