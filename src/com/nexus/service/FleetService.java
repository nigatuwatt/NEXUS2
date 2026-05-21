package com.nexus.service;

import com.nexus.data.DataStore;
import com.nexus.model.EmergencyUnit;
import com.nexus.model.enums.AgencyType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FleetService {
    private final DataStore dataStore;

    public FleetService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public List<EmergencyUnit> getAllUnits() {
        return new ArrayList<>(dataStore.getAppData().getUnits());
    }

    public List<EmergencyUnit> getByAgency(AgencyType agency) {
        return dataStore.getAppData().getUnits().stream()
                .filter(u -> u.getAgency() == agency)
                .collect(Collectors.toList());
    }

    public void releaseUnit(String unitId) throws Exception {
        for (EmergencyUnit unit : dataStore.getAppData().getUnits()) {
            if (unit.getId().equals(unitId)) {
                unit.setAvailable(true);
                dataStore.save();
                return;
            }
        }
    }
}
