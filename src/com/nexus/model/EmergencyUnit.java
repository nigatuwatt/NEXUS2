package com.nexus.model;

import com.nexus.model.enums.AgencyType;
import com.nexus.model.enums.District;

public class EmergencyUnit {
    private String id;
    private AgencyType agency;
    private District district;
    private boolean available;

    public EmergencyUnit() {
    }

    public EmergencyUnit(String id, AgencyType agency, District district, boolean available) {
        this.id = id;
        this.agency = agency;
        this.district = district;
        this.available = available;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public AgencyType getAgency() {
        return agency;
    }

    public void setAgency(AgencyType agency) {
        this.agency = agency;
    }

    public District getDistrict() {
        return district;
    }

    public void setDistrict(District district) {
        this.district = district;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
