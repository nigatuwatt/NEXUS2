package com.nexus.model;

import com.nexus.model.enums.District;
import com.nexus.model.enums.IncidentStatus;
import com.nexus.model.enums.IncidentType;
import com.nexus.model.enums.Priority;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class Incident {
    private String id;
    /** @deprecated Legacy single type from old saves; migrated into requiredTypes. */
    private IncidentType type;
    private List<IncidentType> requiredTypes = new ArrayList<>();
    private Priority priority;
    private District district;
    private IncidentStatus status;
    private LocalDateTime createdAt;
    private List<String> assignedUnitIds = new ArrayList<>();
    private String routeSummary;
    private int etaMinutes;

    public Incident() {
    }

    public Incident(String id, List<IncidentType> requiredTypes, Priority priority, District district) {
        this.id = id;
        setRequiredTypes(requiredTypes);
        this.priority = priority;
        this.district = district;
        this.status = IncidentStatus.OPEN;
        this.createdAt = LocalDateTime.now();
    }

    public void migrateLegacyType() {
        if ((requiredTypes == null || requiredTypes.isEmpty()) && type != null) {
            requiredTypes = new ArrayList<>();
            requiredTypes.add(type);
        }
        if (requiredTypes == null) {
            requiredTypes = new ArrayList<>();
        }
        type = null;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<IncidentType> getRequiredTypes() {
        return requiredTypes;
    }

    public void setRequiredTypes(List<IncidentType> requiredTypes) {
        if (requiredTypes == null || requiredTypes.isEmpty()) {
            this.requiredTypes = new ArrayList<>();
            return;
        }
        Set<IncidentType> unique = new LinkedHashSet<>(requiredTypes);
        this.requiredTypes = new ArrayList<>(unique);
    }

    public String getTypesDisplay() {
        if (requiredTypes == null || requiredTypes.isEmpty()) {
            return "—";
        }
        return requiredTypes.stream()
                .map(IncidentType::getLabel)
                .collect(Collectors.joining(", "));
    }

    public boolean requiresMedical() {
        return requiredTypes != null && requiredTypes.contains(IncidentType.MEDICAL);
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public District getDistrict() {
        return district;
    }

    public void setDistrict(District district) {
        this.district = district;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public void setStatus(IncidentStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<String> getAssignedUnitIds() {
        return assignedUnitIds;
    }

    public void setAssignedUnitIds(List<String> assignedUnitIds) {
        this.assignedUnitIds = assignedUnitIds != null ? assignedUnitIds : new ArrayList<>();
    }

    public String getRouteSummary() {
        return routeSummary;
    }

    public void setRouteSummary(String routeSummary) {
        this.routeSummary = routeSummary;
    }

    public int getEtaMinutes() {
        return etaMinutes;
    }

    public void setEtaMinutes(int etaMinutes) {
        this.etaMinutes = etaMinutes;
    }

    public String getLocationDisplay() {
        return district != null ? district.getDisplayName() : "—";
    }
}
