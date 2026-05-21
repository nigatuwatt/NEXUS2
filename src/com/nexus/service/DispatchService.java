package com.nexus.service;

import com.nexus.data.DataStore;
import com.nexus.graph.CityGraph;
import com.nexus.graph.Dijkstra;
import com.nexus.model.EmergencyUnit;
import com.nexus.model.Incident;
import com.nexus.model.enums.AgencyType;
import com.nexus.model.enums.District;
import com.nexus.model.enums.IncidentStatus;
import com.nexus.model.enums.IncidentType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Comparator;

public class DispatchService {
    private final DataStore dataStore;
    private final FleetService fleetService;
    private final HospitalService hospitalService;

    public DispatchService(DataStore dataStore, FleetService fleetService, HospitalService hospitalService) {
        this.dataStore = dataStore;
        this.fleetService = fleetService;
        this.hospitalService = hospitalService;
    }

    public void dispatch(String incidentId) throws Exception {
        Incident incident = findActive(incidentId);
        incident.migrateLegacyType();
        if (incident.getRequiredTypes().isEmpty()) {
            throw new IllegalArgumentException("Incident has no required response types.");
        }

        CityGraph graph = dataStore.getCityGraph();
        List<String> routeParts = new ArrayList<>();
        int maxEta = 0;
        Set<AgencyType> agenciesHandled = new HashSet<>();

        for (IncidentType reqType : incident.getRequiredTypes()) {
            AgencyType agency = AgencyType.forIncidentType(reqType);
            if (agenciesHandled.contains(agency) || hasAssignedAgency(incident, agency)) {
                agenciesHandled.add(agency);
                continue;
            }

            EmergencyUnit unit = findNearestAvailableUnit(agency, incident.getDistrict())
                    .orElseThrow(() -> new IllegalStateException(
                            "No available " + agency.getLabel() + " unit for " + incident.getId() + "."));

            Dijkstra.PathResult path = Dijkstra.shortestPath(graph, unit.getDistrict(), incident.getDistrict());
            if (!path.isReachable()) {
                throw new IllegalStateException("No route for " + agency.getLabel() + " to " + incident.getLocationDisplay());
            }

            unit.setAvailable(false);
            incident.getAssignedUnitIds().add(unit.getId());
            routeParts.add(agency.getLabel() + ": " + unit.getId() + " (" + path.getTotalMinutes() + " min)");
            maxEta = Math.max(maxEta, path.getTotalMinutes());
            agenciesHandled.add(agency);
        }

        incident.setRouteSummary(String.join(" | ", routeParts));
        incident.setEtaMinutes(maxEta);
        incident.setStatus(IncidentStatus.DISPATCHED);

        if (incident.requiresMedical()) {
            hospitalService.assignBedForMedicalIncident()
                    .orElseThrow(() -> new IllegalStateException("No hospital beds available for medical response."));
        }

        dataStore.save();
    }

    public int dispatchAllOpen() throws Exception {
        List<Incident> open = new ArrayList<>();
        for (Incident i : dataStore.getAppData().getActiveIncidents()) {
            i.migrateLegacyType();
            if (i.getStatus() == IncidentStatus.OPEN) {
                open.add(i);
            }
        }
        if (open.isEmpty()) {
            return 0;
        }

        int success = 0;
        List<String> failures = new ArrayList<>();
        for (Incident incident : open) {
            try {
                dispatch(incident.getId());
                success++;
            } catch (Exception e) {
                failures.add(incident.getId() + ": " + e.getMessage());
            }
        }

        if (success == 0 && !failures.isEmpty()) {
            throw new Exception(String.join("\n", failures));
        }
        return success;
    }

    public void dispatchAndComplete(String incidentId) throws Exception {
        Incident incident = findActive(incidentId);
        if (incident.getStatus() == IncidentStatus.OPEN) {
            dispatch(incidentId);
        }
        incident = findActive(incidentId);
        if (incident.getStatus() != IncidentStatus.DISPATCHED) {
            throw new IllegalStateException("Incident must be dispatched before completing.");
        }
        incident.setStatus(IncidentStatus.COMPLETED);
        dataStore.getAppData().getActiveIncidents().remove(incident);
        dataStore.getAppData().getHistory().add(0, incident);
        dataStore.save();
    }

    private Incident findActive(String incidentId) {
        return dataStore.getAppData().getActiveIncidents().stream()
                .filter(i -> i.getId().equals(incidentId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Incident not found."));
    }

    private boolean hasAssignedAgency(Incident incident, AgencyType agency) {
        for (String unitId : incident.getAssignedUnitIds()) {
            for (EmergencyUnit u : dataStore.getAppData().getUnits()) {
                if (u.getId().equals(unitId) && u.getAgency() == agency) {
                    return true;
                }
            }
        }
        return false;
    }

    private Optional<EmergencyUnit> findNearestAvailableUnit(AgencyType agency, District target) {
        CityGraph graph = dataStore.getCityGraph();
        return dataStore.getAppData().getUnits().stream()
                .filter(u -> u.getAgency() == agency && u.isAvailable())
                .min(Comparator.comparingInt(u -> {
                    Dijkstra.PathResult p = Dijkstra.shortestPath(graph, u.getDistrict(), target);
                    return p.isReachable() ? p.getTotalMinutes() : Integer.MAX_VALUE;
                }));
    }
}
