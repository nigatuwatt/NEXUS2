package com.nexus.model.enums;

public enum IncidentType {
    FIRE("Fire"),
    MEDICAL("Medical"),
    CRIME("Crime / Police");

    private final String label;

    IncidentType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
