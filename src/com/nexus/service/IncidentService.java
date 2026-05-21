package com.nexus.service;

import com.nexus.data.DataStore;
import com.nexus.model.Incident;
import com.nexus.model.enums.District;
import com.nexus.model.enums.IncidentStatus;
import com.nexus.model.enums.IncidentType;
import com.nexus.model.enums.Priority;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class IncidentService {
    private final DataStore dataStore;

    public IncidentService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public Incident create(List<IncidentType> requiredTypes, Priority priority, District district)
            throws Exception {
        if (requiredTypes == null || requiredTypes.isEmpty()) {
            throw new IllegalArgumentException("Select at least one incident type.");
        }
        int num = dataStore.getAppData().getNextIncidentNumber();
        String id = String.format("INC-%04d", num);
        dataStore.getAppData().setNextIncidentNumber(num + 1);
        Incident incident = new Incident(id, requiredTypes, priority, district);
        dataStore.getAppData().getActiveIncidents().add(incident);
        dataStore.save();
        return incident;
    }

    public void update(String id, List<IncidentType> requiredTypes, Priority priority, District district)
            throws Exception {
        if (requiredTypes == null || requiredTypes.isEmpty()) {
            throw new IllegalArgumentException("Select at least one incident type.");
        }
        Incident incident = findActive(id).orElseThrow(() -> new IllegalArgumentException("Incident not found."));
        if (incident.getStatus() == IncidentStatus.COMPLETED) {
            throw new IllegalStateException("Cannot edit a completed incident.");
        }
        incident.setRequiredTypes(requiredTypes);
        incident.setPriority(priority);
        incident.setDistrict(district);
        dataStore.save();
    }

    public void delete(String id) throws Exception {
        List<Incident> list = dataStore.getAppData().getActiveIncidents();
        boolean removed = list.removeIf(i -> i.getId().equals(id));
        if (!removed) {
            throw new IllegalArgumentException("Incident not found.");
        }
        dataStore.save();
    }

    public void complete(String id) throws Exception {
        Incident incident = findActive(id).orElseThrow(() -> new IllegalArgumentException("Incident not found."));
        incident.setStatus(IncidentStatus.COMPLETED);
        dataStore.getAppData().getActiveIncidents().remove(incident);
        dataStore.getAppData().getHistory().add(0, incident);
        dataStore.save();
    }

    public List<Incident> getActiveIncidents() {
        return new ArrayList<>(dataStore.getAppData().getActiveIncidents());
    }

    public List<Incident> getHistory() {
        return new ArrayList<>(dataStore.getAppData().getHistory());
    }

    public Optional<Incident> findActive(String id) {
        return dataStore.getAppData().getActiveIncidents().stream()
                .filter(i -> i.getId().equals(id))
                .findFirst();
    }
}
