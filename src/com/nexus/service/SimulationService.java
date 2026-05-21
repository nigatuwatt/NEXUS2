package com.nexus.service;

import com.nexus.data.DataStore;
import com.nexus.model.EmergencyUnit;
import com.nexus.model.Incident;
import com.nexus.model.enums.District;
import com.nexus.model.enums.IncidentType;
import com.nexus.model.enums.Priority;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** Resets simulation state and randomizes fleet positions. */
public class SimulationService {
    private final DataStore dataStore;
    private final IncidentService incidentService;
    private final Random random = new Random();

    public SimulationService(DataStore dataStore, IncidentService incidentService) {
        this.dataStore = dataStore;
        this.incidentService = incidentService;
    }

    /**
     * Restarts operational state: seed units/hospitals, all units available,
     * clears active incidents (history and operators unchanged).
     */
    public void restartStates() throws Exception {
        dataStore.reloadSeedFleetAndHospitals();
        dataStore.getAppData().getActiveIncidents().clear();
        dataStore.save();
    }

    /** Creates one incident with random type(s), priority, and district. */
    public Incident generateRandomIncident() throws Exception {
        District district = District.values()[random.nextInt(District.values().length)];
        Priority priority = Priority.values()[random.nextInt(Priority.values().length)];
        List<IncidentType> types = pickRandomTypes();
        return incidentService.create(types, priority, district);
    }

    private List<IncidentType> pickRandomTypes() {
        List<IncidentType> all = Arrays.asList(IncidentType.values());
        List<IncidentType> picked = new ArrayList<>();
        for (IncidentType t : all) {
            if (random.nextBoolean()) {
                picked.add(t);
            }
        }
        if (picked.isEmpty()) {
            picked.add(all.get(random.nextInt(all.size())));
        }
        return picked;
    }

    /** Moves every unit to a random district; marks all units available. */
    public void randomizeUnitLocations() throws Exception {
        District[] districts = District.values();
        for (EmergencyUnit unit : dataStore.getAppData().getUnits()) {
            unit.setDistrict(districts[random.nextInt(districts.length)]);
            unit.setAvailable(true);
        }
        dataStore.save();
    }
}
