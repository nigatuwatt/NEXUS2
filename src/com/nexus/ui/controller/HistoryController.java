package com.nexus.ui.controller;

import com.nexus.NexusContext;
import com.nexus.model.Incident;
import com.nexus.util.SceneNavigator;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class HistoryController {
    @FXML
    private TableView<Incident> historyTable;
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

    @FXML
    private void initialize() {
        historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        historyTable.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        VBox.setVgrow(historyTable, Priority.ALWAYS);

        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        typeCol.setCellValueFactory(cd -> {
            cd.getValue().migrateLegacyType();
            return new SimpleStringProperty(cd.getValue().getTypesDisplay());
        });
        locationCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getLocationDisplay()));
        priorityCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getPriority().getLabel()));
        statusCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getStatus().getLabel()));

        styleColumn(idCol);
        styleColumn(typeCol);
        styleColumn(locationCol);
        styleColumn(priorityCol);
        styleColumn(statusCol);

        historyTable.getItems().setAll(NexusContext.get().getIncidentService().getHistory());
    }

    private void styleColumn(TableColumn<Incident, String> column) {
        column.setCellFactory(col -> new TableCell<Incident, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #e0e6f0;");
                }
            }
        });
    }

    @FXML
    private void onBack() throws Exception {
        Stage stage = (Stage) historyTable.getScene().getWindow();
        SceneNavigator.show(stage, "resources/fxml/dashboard.fxml",
                "Addis Ababa Nexus — Dashboard", 1200, 800);
    }
}
