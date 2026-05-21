package com.nexus.model.enums;

public enum IncidentStatus {
    OPEN("Open"),
    DISPATCHED("Dispatched"),
    COMPLETED("Completed");

    private final String label;

    IncidentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
