package com.application_gestion_clinique.controller;

import com.application_gestion_clinique.model.Medecin;
import com.application_gestion_clinique.model.Patient;
import com.application_gestion_clinique.model.RendezVous;
import com.application_gestion_clinique.service.PatientService;
import com.application_gestion_clinique.service.RendezVousService;
import com.application_gestion_clinique.repository.UtilisateurRepository;
import com.application_gestion_clinique.model.enums.StatutRendezVous;
import com.application_gestion_clinique.util.NavigationUtil;
import com.application_gestion_clinique.util.SessionUtilisateur;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class RendezVousController implements Initializable {

    @FXML private TableView<RendezVous> rdvTable;
    @FXML private TableColumn<RendezVous, String> dateCol;
    @FXML private TableColumn<RendezVous, String> patientCol;
    @FXML private TableColumn<RendezVous, String> medecinCol;
    @FXML private TableColumn<RendezVous, String> motifCol;
    @FXML private TableColumn<RendezVous, String> statutCol;
    @FXML private TableColumn<RendezVous, Void>   actionsCol;

    private final RendezVousService rdvService      = new RendezVousService();
    private final PatientService patientService     = new PatientService();
    private final UtilisateurRepository utilisateurRepo = new UtilisateurRepository();
    private final DateTimeFormatter fmt             = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        chargerRdv();
    }

    private void configurerColonnes() {
        dateCol.setCellValueFactory(c    -> new SimpleStringProperty(c.getValue().getDateHeure().format(fmt)));
        patientCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatient().getPrenom() + " " + c.getValue().getPatient().getNom()));
        medecinCol.setCellValueFactory(c -> new SimpleStringProperty("Dr. " + c.getValue().getMedecin().getNom()));
        motifCol.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().getMotif()));
        statutCol.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getStatut().toString()));

        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button btnAnnuler = new Button(" Annuler");
            private final HBox box = new HBox(8, btnAnnuler);
            {
                btnAnnuler.setStyle("-fx-background-color:#ef4444;-fx-text-fill:white;-fx-cursor:hand;");
                btnAnnuler.setOnAction(e -> {
                    RendezVous rdv = getTableView().getItems().get(getIndex());
                    rdvService.annuler(rdv.getId());
                    chargerRdv();
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                RendezVous rdv = empty ? null : getTableView().getItems().get(getIndex());
                setGraphic(!empty && rdv.getStatut() == StatutRendezVous.PROGRAMME ? box : null);
            }
        });
    }

    private void chargerRdv() {
        List<RendezVous> rdvs = rdvService.rdvDuJour();
        rdvTable.setItems(FXCollections.observableArrayList(rdvs));
    }

    @FXML
    public void handleAjouter() {
        List<Patient> patients   = patientService.tousLesPatients();
        List<Medecin> medecins   = utilisateurRepo.findAllMedecins();

        Dialog<RendezVous> dialog = new Dialog<>();
        dialog.setTitle("Nouveau Rendez-vous");

        ComboBox<Patient> patientBox   = new ComboBox<>(FXCollections.observableArrayList(patients));
        ComboBox<Medecin> medecinBox   = new ComboBox<>(FXCollections.observableArrayList(medecins));
        DatePicker datePicker          = new DatePicker();
        ComboBox<String> heureBox      = new ComboBox<>();
        TextField motifField           = new TextField();

        // Créneaux horaires disponibles
        for (int h = 8; h <= 18; h++)
            for (int m : new int[]{0, 30})
                heureBox.getItems().add(String.format("%02d:%02d", h, m));

        patientBox.setPromptText("Choisir un patient");
        medecinBox.setPromptText("Choisir un médecin");
        heureBox.setPromptText("Heure");

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        grid.addRow(0, new Label("Patient *"),  patientBox);
        grid.addRow(1, new Label("Médecin *"),  medecinBox);
        grid.addRow(2, new Label("Date *"),     datePicker);
        grid.addRow(3, new Label("Heure *"),    heureBox);
        grid.addRow(4, new Label("Motif"),      motifField);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK && patientBox.getValue() != null
                    && medecinBox.getValue() != null && datePicker.getValue() != null
                    && heureBox.getValue() != null) {

                String[] parts = heureBox.getValue().split(":");
                LocalDateTime dt = datePicker.getValue()
                        .atTime(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));

                try {
                    return rdvService.planifier(dt, motifField.getText(),
                            patientBox.getValue(), medecinBox.getValue());
                } catch (IllegalStateException ex) {
                    new Alert(Alert.AlertType.ERROR, ex.getMessage(), ButtonType.OK).showAndWait();
                }
            }
            return null;
        });

        dialog.showAndWait();
        chargerRdv();
    }

    // Navigation
    @FXML void showDashboard(ActionEvent e)    { try { NavigationUtil.naviguer(e, "dashboard.fxml");    } catch (Exception ex) { ex.printStackTrace(); } }
    @FXML void showPatients(ActionEvent e)     { try { NavigationUtil.naviguer(e, "patients.fxml");     } catch (Exception ex) { ex.printStackTrace(); } }
    @FXML void showConsultations(ActionEvent e){ try { NavigationUtil.naviguer(e, "consultation.fxml"); } catch (Exception ex) { ex.printStackTrace(); } }
    @FXML void showFactures(ActionEvent e)     { try { NavigationUtil.naviguer(e, "facture.fxml");      } catch (Exception ex) { ex.printStackTrace(); } }
    @FXML void handleLogout(ActionEvent e)     { SessionUtilisateur.fermerSession(); try { NavigationUtil.naviguer(e, "login.fxml"); } catch (Exception ex) { ex.printStackTrace(); } }
}