package com.application_gestion_clinique.controller;

import com.application_gestion_clinique.model.Consultation;
import com.application_gestion_clinique.model.RendezVous;
import com.application_gestion_clinique.model.enums.StatutRendezVous;
import com.application_gestion_clinique.service.ConsultationService;
import com.application_gestion_clinique.service.RendezVousService;
import com.application_gestion_clinique.util.NavigationUtil;
import com.application_gestion_clinique.util.SessionUtilisateur;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class ConsultationController implements Initializable {

    @FXML private TableView<Consultation> consultTable;
    @FXML private TableColumn<Consultation, String> dateCol;
    @FXML private TableColumn<Consultation, String> patientCol;
    @FXML private TableColumn<Consultation, String> medecinCol;
    @FXML private TableColumn<Consultation, String> diagnosticCol;
    @FXML private TableColumn<Consultation, Void>   actionsCol;

    private final ConsultationService consultService = new ConsultationService();
    private final RendezVousService rdvService       = new RendezVousService();
    private final DateTimeFormatter fmt              = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        chargerConsultations();
    }

    private void configurerColonnes() {
        dateCol.setCellValueFactory(c      -> new SimpleStringProperty(c.getValue().getDateConsultation().format(fmt)));
        patientCol.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().getPatient().getPrenom() + " " + c.getValue().getPatient().getNom()));
        medecinCol.setCellValueFactory(c   -> new SimpleStringProperty("Dr. " + c.getValue().getMedecin().getNom()));
        diagnosticCol.setCellValueFactory(c-> new SimpleStringProperty(c.getValue().getDiagnostic()));

        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button btnPdf = new Button("📄 Ordonnance");
            {
                btnPdf.setStyle("-fx-background-color:#10b981;-fx-text-fill:white;-fx-cursor:hand;");
                btnPdf.setOnAction(e -> {
                    Consultation c = getTableView().getItems().get(getIndex());
                    genererOrdonnance(c);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnPdf);
            }
        });
    }

    private void chargerConsultations() {
        consultTable.setItems(FXCollections.observableArrayList(consultService.toutesLesConsultations()));
    }

    @FXML
    public void handleAjouter() {
        // Récupère les RDV PROGRAMMÉS disponibles
        List<RendezVous> rdvDisponibles = rdvService.rdvDuJour().stream()
                .filter(r -> r.getStatut() == StatutRendezVous.PROGRAMME)
                .toList();

        if (rdvDisponibles.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION,
                    "Aucun rendez-vous programmé aujourd'hui.", ButtonType.OK).showAndWait();
            return;
        }

        Dialog<Consultation> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle Consultation");

        ComboBox<RendezVous> rdvBox = new ComboBox<>(FXCollections.observableArrayList(rdvDisponibles));
        rdvBox.setPromptText("Choisir un rendez-vous");
        // Affiche le patient + heure dans la liste
        rdvBox.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(RendezVous r, boolean empty) {
                super.updateItem(r, empty);
                setText(empty || r == null ? null :
                        r.getPatient().getPrenom() + " " + r.getPatient().getNom()
                                + " — " + r.getDateHeure().format(DateTimeFormatter.ofPattern("HH:mm")));
            }
        });
        rdvBox.setButtonCell(rdvBox.getCellFactory().call(null));

        TextArea diagnosticArea    = new TextArea(); diagnosticArea.setPromptText("Diagnostic..."); diagnosticArea.setPrefRowCount(3);
        TextArea observationsArea  = new TextArea(); observationsArea.setPromptText("Observations..."); observationsArea.setPrefRowCount(3);
        TextArea prescriptionArea  = new TextArea(); prescriptionArea.setPromptText("Prescription..."); prescriptionArea.setPrefRowCount(3);

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        grid.addRow(0, new Label("Rendez-vous *"),  rdvBox);
        grid.addRow(1, new Label("Diagnostic"),     diagnosticArea);
        grid.addRow(2, new Label("Observations"),   observationsArea);
        grid.addRow(3, new Label("Prescription"),   prescriptionArea);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK && rdvBox.getValue() != null) {
                return consultService.enregistrer(rdvBox.getValue(),
                        diagnosticArea.getText(), observationsArea.getText(), prescriptionArea.getText());
            }
            return null;
        });

        dialog.showAndWait();
        chargerConsultations();
    }

    private void genererOrdonnance(Consultation consultation) {
        try {
            com.application_gestion_clinique.util.PdfGenerateur.genererOrdonnance(consultation);
            new Alert(Alert.AlertType.INFORMATION, "Ordonnance générée avec succès !", ButtonType.OK).showAndWait();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Erreur PDF : " + e.getMessage(), ButtonType.OK).showAndWait();
        }
    }

    // Navigation
    @FXML void showDashboard(ActionEvent e)  { try { NavigationUtil.naviguer(e, "dashboard.fxml");  } catch (Exception ex) { ex.printStackTrace(); } }
    @FXML void showPatients(ActionEvent e)   { try { NavigationUtil.naviguer(e, "patients.fxml");   } catch (Exception ex) { ex.printStackTrace(); } }
    @FXML void showRendezVous(ActionEvent e) { try { NavigationUtil.naviguer(e, "rendezVous.fxml"); } catch (Exception ex) { ex.printStackTrace(); } }
    @FXML void showFactures(ActionEvent e)   { try { NavigationUtil.naviguer(e, "facture.fxml");    } catch (Exception ex) { ex.printStackTrace(); } }
    @FXML void handleLogout(ActionEvent e)   { SessionUtilisateur.fermerSession(); try { NavigationUtil.naviguer(e, "login.fxml"); } catch (Exception ex) { ex.printStackTrace(); } }
}