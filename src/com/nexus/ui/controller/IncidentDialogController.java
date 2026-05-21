package com.nexus.ui.controller;

import com.nexus.model.Incident;
import com.nexus.model.enums.District;
import com.nexus.model.enums.IncidentType;
import com.nexus.model.enums.Priority;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;

public class IncidentDialogController {
    @FXML
    private CheckBox fireCheck;
    @FXML
    private CheckBox medicalCheck;
    @FXML
    private CheckBox crimeCheck;
    @FXML
    private Label typeErrorLabel;
    @FXML
    private ComboBox<Priority> priorityBox;
    @FXML
    private ComboBox<District> locationBox;

    @FXML
    private void initialize() {
        priorityBox.setItems(FXCollections.observableArrayList(Priority.values()));
        locationBox.setItems(FXCollections.observableArrayList(District.values()));
        locationBox.setConverter(new StringConverter<District>() {
            @Override
            public String toString(District d) {
                return d == null ? "" : d.getDisplayName();
            }

            @Override
            public District fromString(String s) {
                return null;
            }
        });
    }

    public void loadIncident(Incident incident) {
        if (incident == null) {
            fireCheck.setSelected(true);
            priorityBox.setValue(Priority.NORMAL);
            locationBox.setValue(District.BOLE);
            return;
        }
        incident.migrateLegacyType();
        fireCheck.setSelected(incident.getRequiredTypes().contains(IncidentType.FIRE));
        medicalCheck.setSelected(incident.getRequiredTypes().contains(IncidentType.MEDICAL));
        crimeCheck.setSelected(incident.getRequiredTypes().contains(IncidentType.CRIME));
        priorityBox.setValue(incident.getPriority());
        locationBox.setValue(incident.getDistrict());
    }

    public boolean validate() {
        boolean ok = fireCheck.isSelected() || medicalCheck.isSelected() || crimeCheck.isSelected();
        typeErrorLabel.setVisible(!ok);
        typeErrorLabel.setManaged(!ok);
        return ok;
    }

    public List<IncidentType> getSelectedTypes() {
        List<IncidentType> types = new ArrayList<>();
        if (fireCheck.isSelected()) {
            types.add(IncidentType.FIRE);
        }
        if (medicalCheck.isSelected()) {
            types.add(IncidentType.MEDICAL);
        }
        if (crimeCheck.isSelected()) {
            types.add(IncidentType.CRIME);
        }
        return types;
    }

    public Priority getPriority() {
        return priorityBox.getValue();
    }

    public District getDistrict() {
        return locationBox.getValue();
    }
}
