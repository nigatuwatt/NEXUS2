package com.nexus.ui;

import com.nexus.model.Incident;
import com.nexus.model.enums.District;
import com.nexus.model.enums.IncidentType;
import com.nexus.model.enums.Priority;
import com.nexus.ui.controller.IncidentDialogController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.stage.Modality;
import javafx.stage.Window;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

public final class IncidentDialog {
    private IncidentDialog() {
    }

    public static Optional<IncidentFormResult> show(Window owner, Incident existing) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    Paths.get("resources/fxml/incident-dialog.fxml").toUri().toURL());
            Parent root = loader.load();
            IncidentDialogController controller = loader.getController();
            controller.loadIncident(existing);

            Dialog<ButtonType> dialog = new Dialog<>();
            if (owner != null) {
                dialog.initOwner(owner);
            }
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.setTitle(existing == null ? "New Incident" : "Edit Incident");
            dialog.getDialogPane().setContent(root);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            dialog.getDialogPane().getStyleClass().add("dialog-pane");

            Path cssPath = Paths.get("resources/css/app.css");
            if (cssPath.toFile().exists()) {
                String css = cssPath.toUri().toString();
                dialog.getDialogPane().getStylesheets().add(css);
            }

            Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
            okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
                if (!controller.validate()) {
                    event.consume();
                }
            });

            Optional<ButtonType> result = dialog.showAndWait();
            if (!result.isPresent() || result.get() != ButtonType.OK || !controller.validate()) {
                return Optional.empty();
            }

            List<IncidentType> types = controller.getSelectedTypes();
            Priority priority = controller.getPriority();
            District district = controller.getDistrict();
            if (types.isEmpty() || priority == null || district == null) {
                return Optional.empty();
            }
            return Optional.of(new IncidentFormResult(types, priority, district));
        } catch (Exception e) {
            throw new RuntimeException("Failed to open incident dialog", e);
        }
    }

    public static final class IncidentFormResult {
        private final List<IncidentType> requiredTypes;
        private final Priority priority;
        private final District district;

        public IncidentFormResult(List<IncidentType> requiredTypes, Priority priority, District district) {
            this.requiredTypes = requiredTypes;
            this.priority = priority;
            this.district = district;
        }

        public List<IncidentType> getRequiredTypes() {
            return requiredTypes;
        }

        public Priority getPriority() {
            return priority;
        }

        public District getDistrict() {
            return district;
        }
    }
}
