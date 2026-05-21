package com.nexus;

import com.nexus.data.DataStore;
import com.nexus.service.AuthService;
import com.nexus.service.DispatchService;
import com.nexus.service.FilterService;
import com.nexus.service.FleetService;
import com.nexus.service.HospitalService;
import com.nexus.service.IncidentService;
import com.nexus.service.SimulationService;

import java.nio.file.Path;
import java.nio.file.Paths;

public final class NexusContext {
    private static NexusContext instance;

    private final DataStore dataStore;
    private final AuthService authService;
    private final IncidentService incidentService;
    private final FleetService fleetService;
    private final HospitalService hospitalService;
    private final DispatchService dispatchService;
    private final FilterService filterService;
    private final SimulationService simulationService;

    private NexusContext(Path projectRoot) throws Exception {
        this.dataStore = new DataStore(projectRoot);
        this.dataStore.initialize();
        this.fleetService = new FleetService(dataStore);
        this.authService = new AuthService(dataStore);
        this.incidentService = new IncidentService(dataStore);
        this.hospitalService = new HospitalService(dataStore);
        this.dispatchService = new DispatchService(dataStore, fleetService, hospitalService);
        this.filterService = new FilterService();
        this.simulationService = new SimulationService(dataStore, incidentService);
    }

    public static void init(Path projectRoot) throws Exception {
        instance = new NexusContext(projectRoot);
    }

    public static NexusContext get() {
        if (instance == null) {
            throw new IllegalStateException("NexusContext not initialized.");
        }
        return instance;
    }

    public static Path defaultProjectRoot() {
        return Paths.get(System.getProperty("user.dir"));
    }

    public DataStore getDataStore() {
        return dataStore;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public IncidentService getIncidentService() {
        return incidentService;
    }

    public FleetService getFleetService() {
        return fleetService;
    }

    public HospitalService getHospitalService() {
        return hospitalService;
    }

    public DispatchService getDispatchService() {
        return dispatchService;
    }

    public FilterService getFilterService() {
        return filterService;
    }

    public SimulationService getSimulationService() {
        return simulationService;
    }
}
