package com.nexus.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.nexus.graph.CityGraph;
import com.nexus.model.AppData;
import com.nexus.model.EmergencyUnit;
import com.nexus.model.Hospital;
import com.nexus.model.Incident;
import com.nexus.model.Operator;
import com.nexus.util.LocalDateTimeAdapter;
import com.nexus.util.ResourceLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class DataStore {
    private static final String APP_DATA_FILE = "nexus-data.json";

    private final Gson gson;
    private final Path dataFile;
    private AppData appData;
    private CityGraph cityGraph;
    private Operator currentOperator;

    public DataStore(Path projectRoot) {
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .setPrettyPrinting()
                .create();
        this.dataFile = projectRoot.resolve("data").resolve(APP_DATA_FILE);
        this.appData = new AppData();
    }

    public void initialize() throws IOException {
        loadGraph();
        if (Files.exists(dataFile)) {
            loadAppData();
        } else {
            seedFromResources();
            save();
        }
    }

    private void loadGraph() throws IOException {
        String json = ResourceLoader.readText("resources/data/graph.json");
        Map<?, ?> root = gson.fromJson(json, Map.class);
        @SuppressWarnings("unchecked")
        List<List<Object>> edges = (List<List<Object>>) root.get("edges");
        cityGraph = CityGraph.fromJsonEdges(edges);
    }

    private void seedFromResources() throws IOException {
        appData = new AppData();
        appData.getOperators().add(new Operator("admin", hash("admin123"), "System Admin"));
        applySeedFleetAndHospitals();
    }

    public void reloadSeedFleetAndHospitals() throws IOException {
        applySeedFleetAndHospitals();
    }

    private void applySeedFleetAndHospitals() throws IOException {
        Type unitListType = new TypeToken<List<EmergencyUnit>>() {}.getType();
        List<EmergencyUnit> units = gson.fromJson(
                ResourceLoader.readText("resources/data/seed-units.json"), unitListType);
        appData.setUnits(units);

        Type hospitalListType = new TypeToken<List<Hospital>>() {}.getType();
        List<Hospital> hospitals = gson.fromJson(
                ResourceLoader.readText("resources/data/seed-hospitals.json"), hospitalListType);
        appData.setHospitals(hospitals);
    }

    private void loadAppData() throws IOException {
        try (Reader reader = Files.newBufferedReader(dataFile, StandardCharsets.UTF_8)) {
            AppData loaded = gson.fromJson(reader, AppData.class);
            if (loaded != null) {
                appData = loaded;
                migrateIncidents();
            }
        }
    }

    private void migrateIncidents() {
        for (Incident i : appData.getActiveIncidents()) {
            i.migrateLegacyType();
        }
        for (Incident i : appData.getHistory()) {
            i.migrateLegacyType();
        }
    }

    public void save() throws IOException {
        Files.createDirectories(dataFile.getParent());
        try (Writer writer = Files.newBufferedWriter(dataFile, StandardCharsets.UTF_8)) {
            gson.toJson(appData, writer);
        }
    }

    public AppData getAppData() {
        return appData;
    }

    public CityGraph getCityGraph() {
        return cityGraph;
    }

    public Operator getCurrentOperator() {
        return currentOperator;
    }

    public void setCurrentOperator(Operator currentOperator) {
        this.currentOperator = currentOperator;
    }

    public static String hash(String password) {
        return Integer.toHexString(password.hashCode());
    }

    public Gson getGson() {
        return gson;
    }
}
