package com.nexus.model;

import java.util.ArrayList;
import java.util.List;

/** Root object persisted to JSON via Gson. */
public class AppData {
    private List<Operator> operators = new ArrayList<>();
    private List<Incident> activeIncidents = new ArrayList<>();
    private List<Incident> history = new ArrayList<>();
    private List<EmergencyUnit> units = new ArrayList<>();
    private List<Hospital> hospitals = new ArrayList<>();
    private int nextIncidentNumber = 1;

    public List<Operator> getOperators() {
        return operators;
    }

    public void setOperators(List<Operator> operators) {
        this.operators = operators != null ? operators : new ArrayList<>();
    }

    public List<Incident> getActiveIncidents() {
        return activeIncidents;
    }

    public void setActiveIncidents(List<Incident> activeIncidents) {
        this.activeIncidents = activeIncidents != null ? activeIncidents : new ArrayList<>();
    }

    public List<Incident> getHistory() {
        return history;
    }

    public void setHistory(List<Incident> history) {
        this.history = history != null ? history : new ArrayList<>();
    }

    public List<EmergencyUnit> getUnits() {
        return units;
    }

    public void setUnits(List<EmergencyUnit> units) {
        this.units = units != null ? units : new ArrayList<>();
    }

    public List<Hospital> getHospitals() {
        return hospitals;
    }

    public void setHospitals(List<Hospital> hospitals) {
        this.hospitals = hospitals != null ? hospitals : new ArrayList<>();
    }

    public int getNextIncidentNumber() {
        return nextIncidentNumber;
    }

    public void setNextIncidentNumber(int nextIncidentNumber) {
        this.nextIncidentNumber = nextIncidentNumber;
    }
}
