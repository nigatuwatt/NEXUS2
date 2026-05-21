package com.nexus.model.enums;

public enum AgencyType {
    FIRE("Fire"),
    POLICE("Police"),
    MEDICAL("Medical");

    private final String label;

    AgencyType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static AgencyType forIncidentType(IncidentType type) {
        switch (type) {
            case FIRE:
                return FIRE;
            case CRIME:
                return POLICE;
            case MEDICAL:
                return MEDICAL;
            default:
                throw new IllegalArgumentException("Unknown incident type: " + type);
        }
    }
}
