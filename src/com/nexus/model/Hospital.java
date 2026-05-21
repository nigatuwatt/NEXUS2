package com.nexus.model;

import com.nexus.model.enums.District;

public class Hospital {
    private String id;
    private String name;
    private District district;
    private int totalBeds;
    private int occupiedBeds;

    public Hospital() {
    }

    public Hospital(String id, String name, District district, int totalBeds, int occupiedBeds) {
        this.id = id;
        this.name = name;
        this.district = district;
        this.totalBeds = totalBeds;
        this.occupiedBeds = occupiedBeds;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public District getDistrict() {
        return district;
    }

    public void setDistrict(District district) {
        this.district = district;
    }

    public int getTotalBeds() {
        return totalBeds;
    }

    public void setTotalBeds(int totalBeds) {
        this.totalBeds = totalBeds;
    }

    public int getOccupiedBeds() {
        return occupiedBeds;
    }

    public void setOccupiedBeds(int occupiedBeds) {
        this.occupiedBeds = occupiedBeds;
    }

    public int getAvailableBeds() {
        return Math.max(0, totalBeds - occupiedBeds);
    }

    public String getBedStatus() {
        return occupiedBeds + "/" + totalBeds;
    }

    public boolean isFull() {
        return getAvailableBeds() == 0;
    }
}
