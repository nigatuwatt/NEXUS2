package com.nexus.service;

import com.nexus.data.DataStore;
import com.nexus.model.Hospital;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class HospitalService {
    private final DataStore dataStore;

    public HospitalService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public List<Hospital> getAll() {
        return new ArrayList<>(dataStore.getAppData().getHospitals());
    }

    public Optional<Hospital> assignBedForMedicalIncident() throws Exception {
        Optional<Hospital> best = dataStore.getAppData().getHospitals().stream()
                .filter(h -> h.getAvailableBeds() > 0)
                .max(Comparator.comparingInt(Hospital::getAvailableBeds));
        if (best.isPresent()) {
            Hospital h = best.get();
            h.setOccupiedBeds(h.getOccupiedBeds() + 1);
            dataStore.save();
        }
        return best;
    }
}
