package com.orchestrate.core;

public enum Priority {
    ELECTIVE(1),
    ROUTINE(2),
    URGENT(3),
    EMERGENCY(4);

    private final int weight;

    Priority(int weight) {
        this.weight = weight;
    }

    public int weight() {
        return weight;
    }
}
