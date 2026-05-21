package com.nexus.model.enums;

public enum Priority {
    CRITICAL("Critical"),
    HIGH("High"),
    NORMAL("Normal");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
