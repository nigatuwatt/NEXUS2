package com.nexus.ui.controller;

import com.nexus.NexusContext;
import com.nexus.model.EmergencyUnit;
import com.nexus.model.Hospital;
import com.nexus.model.Incident;
import com.nexus.model.enums.AgencyType;
import com.nexus.model.enums.District;
import com.nexus.model.enums.IncidentType;
import com.nexus.model.enums.Priority;
import com.nexus.service.FilterService;
import com.nexus.service.IncidentService;
import com.nexus.ui.IncidentDialog;
import com.nexus.util.SceneNavigator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DashboardController {
    @FXML
    private Label operatorLabel;
    @FXML
    private HBox districtBar;
    @FXML
    private VBox hospitalBox;
    @FXML
    private VBox fireUnitsBox;
    @FXML
    private VBox policeUnitsBox;
    @FXML
    private VBox medicalUnitsBox;
    @FXML
    private ComboBox<String> typeFilter;
    @FXML
    private ComboBox<String> priorityFilter;
    @FXML
    private ComboBox<String> districtFilter;
    @FXML
    private TableView<Incident> incidentTable;
    @FXML
    private TableColumn<Incident, String> idCol;
    @FXML
    private TableColumn<Incident, String> typeCol;
    @FXML
    private TableColumn<Incident, String> locationCol;
    @FXML
    private TableColumn<Incident, String> priorityCol;
    @FXML
    private TableColumn<Incident, String> statusCol;

    // New Interactive Live Map Components
    @FXML
    private WebView mapWebView;
    private WebEngine webEngine;
    private boolean isMapLoaded = false;
    private final Map<District, Coordinate> districtCoordinates = new HashMap<>();

    private List<Incident> allActive = new ArrayList<>();

    // Simple immutable wrapper class to map Addis Ababa locations
    private static class Coordinate {
        final double lat;
        final double lon;
        Coordinate(double lat, double lon) { this.lat = lat; this.lon = lon; }
    }

    @FXML
    private void initialize() {
        if (NexusContext.get().getDataStore().getCurrentOperator() != null) {
            operatorLabel.setText("Operator: "
                    + NexusContext.get().getDataStore().getCurrentOperator().getDisplayName());
        }
        setupCoordinatesLookup();
        setupDistrictBar();
        setupFilters();
        setupTable();
        initMapEngine();
        refreshIncidents();
        refreshStatusPanels();
    }

    private void setupCoordinatesLookup() {
        // Precise latitude/longitude bounds mapping out Addis Ababa districts
        districtCoordinates.put(District.BOLE, new Coordinate(9.0032, 38.7885));
        districtCoordinates.put(District.PIASSA, new Coordinate(9.0354, 38.7522));
        districtCoordinates.put(District.MERKATO, new Coordinate(9.0305, 38.7382));
        districtCoordinates.put(District.KAZANCHIS, new Coordinate(9.0185, 38.7674));
        districtCoordinates.put(District.CMC, new Coordinate(9.0266, 38.8315));
        districtCoordinates.put(District.MEXICO, new Coordinate(9.0108, 38.7454));
        districtCoordinates.put(District.SARBET, new Coordinate(8.9984, 38.7303));
        districtCoordinates.put(District.KOLFE, new Coordinate(9.0382, 38.7052));
        districtCoordinates.put(District.YEKA, new Coordinate(9.0425, 38.7994));
        districtCoordinates.put(District.ARADA, new Coordinate(9.0320, 38.7580));
    }

    private void initMapEngine() {
        if (mapWebView == null) return;
        webEngine = mapWebView.getEngine();

        // Sleek, high-performance dark theme map template using Leaflet.js and OpenStreetMap
        String htmlContent = "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <link rel=\"stylesheet\" href=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.css\" />\n" +
                "    <script src=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.js\"></script>\n" +
                "    <style>\n" +
                "        html, body, #map { height: 100%; margin: 0; padding: 0; background: #1e222b; }\n" +
                "        .leaflet-popup-content-value { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; font-size:12px; }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div id=\"map\"></div>\n" +
                "    <script>\n" +
                "        var map = L.map('map').setView([9.0192, 38.7525], 12);\n" +
                "        var markerLayer = L.layerGroup().addTo(map);\n" +
                "        \n" +
                "        L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png', {\n" +
                "            attribution: '&copy; OpenStreetMap &copy; CARTO'\n" +
                "        }).addTo(map);\n" +
                "\n" +
                "        function clearMarkers() {\n" +
                "            markerLayer.clearLayers();\n" +
                "        }\n" +
                "\n" +
                "        function addIncidentMarker(lat, lon, description) {\n" +
                "            L.marker([lat, lon]).addTo(markerLayer)\n" +
                "                .bindPopup('<div class=\"leaflet-popup-content-value\">' + description + '</div>');\n" +
                "        }\n" +
                "    </script>\n" +
                "</body>\n" +
                "</html>";

        // Listen for engine load status to avoid thread racing errors
        webEngine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                isMapLoaded = true;
                plotAllFilteredIncidentsOnMap();
            }
        });

        webEngine.loadContent(htmlContent);
    }

    private void plotAllFilteredIncidentsOnMap() {
        if (!isMapLoaded || webEngine == null) return;

        // Clear outdated pins from layer memory before plotting current view subset
        webEngine.executeScript("clearMarkers();");

        // Iterate through items visible inside the current TableView
        for (Incident i : incidentTable.getItems()) {
            District d = i.getDistrict();
            if (d == null) {
                // Handle fallback mapping for old legacy district text layouts
                for (District check : District.values()) {
                    if (check.getDisplayName().equalsIgnoreCase(i.getLocationDisplay())) {
                        d = check;
                        break;
                    }
                }
            }

            Coordinate coord = districtCoordinates.get(d);
            if (coord != null) {
                String desc = String.format("<b>Incident %s</b><br/>Type: %s<br/>Priority: %s<br/>Status: %s",
                        i.getId(), i.getTypesDisplay(), i.getPriority().getLabel(), i.getStatus().getLabel());
                
                // Safely scrub any breaking characters out of descriptions before executing JavaScript scripts
                String cleanDesc = desc.replace("'", "\\'");
                String script = String.format("addIncidentMarker(%f, %f, '%s');", coord.lat, coord.lon, cleanDesc);
                webEngine.executeScript(script);
            }
        }
    }

    private void setupDistrictBar() {
        districtBar.getChildren().clear();
        districtBar.setMaxWidth(Double.MAX_VALUE);
        for (District d : District.values()) {
            Label chip = new Label(d.getDisplayName() + "\n(" + d.getIndex() + ")");
            chip.getStyleClass().add("district-chip");
            chip.setAlignment(Pos.CENTER);
            chip.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(chip, javafx.scene.layout.Priority.ALWAYS);
            districtBar.getChildren().add(chip);
        }
    }

    private void setupFilters() {
        typeFilter.setItems(FXCollections.observableArrayList(
                "All", "Fire", "Medical", "Crime / Police"));
        typeFilter.getSelectionModel().selectFirst();
        priorityFilter.setItems(FXCollections.observableArrayList(
                "All", "Critical", "High", "Normal"));
        priorityFilter.getSelectionModel().selectFirst();
        List<String> districts = new ArrayList<>();
        districts.add("All");
        for (District d : District.values()) {
            districts.add(d.getDisplayName());
        }
        districtFilter.setItems(FXCollections.observableArrayList(districts));
        districtFilter.getSelectionModel().selectFirst();
    }

    private void setupTable() {
        incidentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        incidentTable.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        VBox.setVgrow(incidentTable, javafx.scene.layout.Priority.ALWAYS);

        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        typeCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getTypesDisplay()));
        locationCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getLocationDisplay()));
        priorityCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getPriority().getLabel()));
        statusCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getStatus().getLabel()));

        styleTableCell(idCol);
        styleTableCell(typeCol);
        styleTableCell(locationCol);
        styleTableCell(priorityCol);
        styleTableCell(statusCol);

        // When a user selects different incidents inside the table layout, map view responds automatically
        incidentTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null && isMapLoaded) {
                District d = newSel.getDistrict();
                Coordinate coord = districtCoordinates.get(d);
                if (coord != null) {
                    // Pans the camera map view directly to focus on the selected location
                    webEngine.executeScript(String.format("map.panTo([%f, %f]);", coord.lat, coord.lon));
                }
            }
        });
    }

    private void styleTableCell(TableColumn<Incident, String> column) {
        column.setCellFactory(col -> new TableCell<Incident, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item);
                if (!empty && item != null) {
                    setStyle("-fx-text-fill: #e0e6f0;");
                }
            }
        });
    }

    private void refreshIncidents() {
        allActive = NexusContext.get().getIncidentService().getActiveIncidents();
        for (Incident i : allActive) {
            i.migrateLegacyType();
        }
        applyFiltersInternal();
    }

    @FXML
    private void onRestartStates() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Reset hospitals and units to default, clear all active incidents?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Restart simulation state");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn != ButtonType.YES) {
                return;
            }
            try {
                NexusContext.get().getSimulationService().restartStates();
                refreshIncidents();
                refreshStatusPanels();
                alert("Simulation state restarted.");
            } catch (Exception e) {
                alert(e.getMessage());
            }
        });
    }

    @FXML
    private void onRandomLocations() {
        try {
            NexusContext.get().getSimulationService().randomizeUnitLocations();
            refreshStatusPanels();
            plotAllFilteredIncidentsOnMap();
            alert("All units relocated to random districts.");
        } catch (Exception e) {
            alert(e.getMessage());
        }
    }

    private void refreshStatusPanels() {
        refreshHospitals();
        refreshUnits();
    }

    private void refreshHospitals() {
        hospitalBox.getChildren().clear();
        for (Hospital h : NexusContext.get().getHospitalService().getAll()) {
            String line = h.getName() + "  ·  " + h.getBedStatus() + " beds  ·  "
                    + h.getDistrict().getDisplayName();
            Label card = new Label(line);
            if (h.isFull()) {
                card.getStyleClass().add("hospital-card-full");
            } else if (h.getAvailableBeds() <= 2) {
                card.getStyleClass().add("hospital-card-warn");
            } else {
                card.getStyleClass().add("hospital-card-ok");
            }
            card.setMaxWidth(Double.MAX_VALUE);
            hospitalBox.getChildren().add(card);
        }
    }

    private void refreshUnits() {
        populateAgencyBox(fireUnitsBox, AgencyType.FIRE);
        populateAgencyBox(policeUnitsBox, AgencyType.POLICE);
        populateAgencyBox(medicalUnitsBox, AgencyType.MEDICAL);
    }

    private void populateAgencyBox(VBox box, AgencyType agency) {
        box.getChildren().clear();
        Label header = new Label(agency.getLabel());
        header.getStyleClass().add("panel-title");
        box.getChildren().add(header);
        for (EmergencyUnit u : NexusContext.get().getFleetService().getByAgency(agency)) {
            String status = u.isAvailable() ? "FREE" : "BUSY";
            Label card = new Label(u.getId() + " @ " + u.getDistrict().getDisplayName() + " — " + status);
            card.getStyleClass().add(u.isAvailable() ? "unit-card-free" : "unit-card-busy");
            card.setMaxWidth(Double.MAX_VALUE);
            box.getChildren().add(card);
        }
    }

    @FXML
    private void onApplyFilters() {
        applyFiltersInternal();
    }

    @FXML
    private void onClearFilters() {
        typeFilter.getSelectionModel().selectFirst();
        priorityFilter.getSelectionModel().selectFirst();
        districtFilter.getSelectionModel().selectFirst();
        applyFiltersInternal();
    }

    private void applyFiltersInternal() {
        IncidentType type = parseTypeFilter(typeFilter.getValue());
        Priority priority = parsePriorityFilter(priorityFilter.getValue());
        District district = parseDistrictFilter(districtFilter.getValue());
        FilterService fs = NexusContext.get().getFilterService();
        incidentTable.getItems().setAll(fs.filter(allActive, type, priority, district));
        
        // Triggers the map to dynamically re-draw pins matching the filtered subsets
        plotAllFilteredIncidentsOnMap();
    }

    @FXML
    private void onNewIncident() {
        openIncidentDialog(null);
    }

    @FXML
    private void onRandomIncident() {
        try {
            Incident created = NexusContext.get().getSimulationService().generateRandomIncident();
            refreshIncidents();
            incidentTable.getSelectionModel().select(created);
            alert("Random incident created: " + created.getId()
                    + " — " + created.getTypesDisplay()
                    + " @ " + created.getLocationDisplay()
                    + " (" + created.getPriority().getLabel() + ")");
        } catch (Exception e) {
            alert(e.getMessage());
        }
    }

    @FXML
    private void onEdit() {
        Incident selected = incidentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alert("Select an incident to edit.");
            return;
        }
        openIncidentDialog(selected);
    }

    private void openIncidentDialog(Incident existing) {
        Stage stage = (Stage) incidentTable.getScene().getWindow();
        IncidentDialog.show(stage, existing).ifPresent(form -> {
            try {
                IncidentService svc = NexusContext.get().getIncidentService();
                if (existing == null) {
                    svc.create(form.getRequiredTypes(), form.getPriority(), form.getDistrict());
                } else {
                    svc.update(existing.getId(), form.getRequiredTypes(), form.getPriority(), form.getDistrict());
                }
                refreshIncidents();
                refreshStatusPanels();
            } catch (Exception e) {
                alert(e.getMessage());
            }
        });
    }

    @FXML
    private void onDelete() {
        Incident selected = incidentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alert("Select an incident to delete.");
            return;
        }
        try {
            NexusContext.get().getIncidentService().delete(selected.getId());
            refreshIncidents();
        } catch (Exception e) {
            alert(e.getMessage());
        }
    }

    @FXML
    private void onDispatch() {
        Incident selected = incidentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alert("Select an incident to dispatch.");
            return;
        }
        try {
            NexusContext.get().getDispatchService().dispatch(selected.getId());
            refreshIncidents();
            refreshStatusPanels();
            alert("Dispatched: " + selected.getId());
        } catch (Exception e) {
            alert(e.getMessage());
        }
    }

    @FXML
    private void onDispatchAll() {
        try {
            int count = NexusContext.get().getDispatchService().dispatchAllOpen();
            refreshIncidents();
            refreshStatusPanels();
            if (count == 0) {
                alert("No open incidents to dispatch.");
            } else {
                alert("Dispatched " + count + " incident(s).");
            }
        } catch (Exception e) {
            alert(e.getMessage());
        }
    }

    @FXML
    private void onDispatchAndComplete() {
        Incident selected = incidentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alert("Select an incident.");
            return;
        }
        try {
            NexusContext.get().getDispatchService().dispatchAndComplete(selected.getId());
            refreshIncidents();
            refreshStatusPanels();
            alert("Dispatched and completed: " + selected.getId());
        } catch (Exception e) {
            alert(e.getMessage());
        }
    }

    @FXML
    private void onComplete() {
        Incident selected = incidentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alert("Select an incident to complete.");
            return;
        }
        try {
            NexusContext.get().getIncidentService().complete(selected.getId());
            refreshIncidents();
            refreshStatusPanels();
        } catch (Exception e) {
            alert(e.getMessage());
        }
    }

    @FXML
    private void onHistory() throws Exception {
        Stage stage = (Stage) incidentTable.getScene().getWindow();
        SceneNavigator.show(stage, "resources/fxml/history.fxml",
                "Addis Ababa Nexus — History", 1000, 520);
    }

   @FXML
    private void onSignOut() throws Exception {
        NexusContext.get().getAuthService().logout();
        Stage stage = (Stage) incidentTable.getScene().getWindow();
        
        // FIX: Change "resources/fxml/login.fxml" to "/fxml/login.fxml"
        SceneNavigator.show(stage, "/fxml/login.fxml",
                "Addis Ababa Nexus — Sign In", 480, 360);
    }

    private IncidentType parseTypeFilter(String value) {
        if (value == null || "All".equals(value)) {
            return null;
        }
        if ("Fire".equals(value)) {
            return IncidentType.FIRE;
        }
        if ("Medical".equals(value)) {
            return IncidentType.MEDICAL;
        }
        return IncidentType.CRIME;
    }

    private Priority parsePriorityFilter(String value) {
        if (value == null || "All".equals(value)) {
            return null;
        }
        switch (value) {
            case "Critical":
                return Priority.CRITICAL;
            case "High":
                return Priority.HIGH;
            default:
                return Priority.NORMAL;
        }
    }

    private District parseDistrictFilter(String value) {
        if (value == null || "All".equals(value)) {
            return null;
        }
        for (District d : District.values()) {
            if (d.getDisplayName().equals(value)) {
                return d;
            }
        }
        return null;
    }

    private void alert(String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }
}